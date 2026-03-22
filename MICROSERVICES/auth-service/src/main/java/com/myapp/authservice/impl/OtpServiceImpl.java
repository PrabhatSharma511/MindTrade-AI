package com.myapp.authservice.impl;

import com.myapp.authservice.enums.OTPType;
import com.myapp.authservice.exception.AuthErrorCode;
import com.myapp.authservice.exception.AuthException;
import com.myapp.authservice.service.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final int OTP_EXPIRY_MINUTES = 5;

    @Override
    public void sendOtp(String target, OTPType type) {

        String otp = generateOtp();
        String otpKey = buildOtpKey(type, target);

        // Store OTP in Redis with expiry
        redisTemplate.opsForValue().set(
                otpKey,
                otp,
                Duration.ofMinutes(OTP_EXPIRY_MINUTES)
        );

        // TODO: Integrate SMS / Email provider here
        System.out.println("OTP for " + target + " is: " + otp);
    }

    @Override
    public void verifyOtp(String target, String otp, OTPType type) {

        String otpKey = buildOtpKey(type, target);
        String savedOtp = redisTemplate.opsForValue().get(otpKey);

        if (savedOtp == null) {
            throw new AuthException(AuthErrorCode.OTP_EXPIRED_NOT_FOUND);
        }

        if (!savedOtp.equals(otp)) {
            throw new AuthException(AuthErrorCode.OTP_INVALID);
        }

        // Mark verified
        String verifiedKey = buildVerifiedKey(type, target);
        redisTemplate.opsForValue().set(verifiedKey, "true");

        // Delete OTP after successful verification
        redisTemplate.delete(otpKey);
    }

    // ---------------- HELPERS ----------------

    private String generateOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    private String buildOtpKey(OTPType type, String target) {
        return "OTP:" + type.name() + ":" + target;
    }

    private String buildVerifiedKey(OTPType type, String target) {

        return switch (type) {
            case EMAIL -> "VERIFIED:EMAIL:" + target;
            case MOBILE -> "VERIFIED:MOBILE:" + target;
            case PASSWORD_RESET -> "VERIFIED:PASSWORD_RESET:" + target;
        };
    }
}
