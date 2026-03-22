package com.myapp.authservice.controller;

import com.myapp.authservice.dto.SendEmailOtpRequest;
import com.myapp.authservice.dto.SendMobileOtpRequest;
import com.myapp.authservice.dto.SendOtpRequest;
import com.myapp.authservice.dto.VerifyOtpRequest;
import com.myapp.authservice.enums.OTPType;
import com.myapp.authservice.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class OtpController {

    private final OtpService otpService;

    // -------- MOBILE --------
    @PostMapping("/send-mobile-otp")
    public String sendMobileOtp(@Valid @RequestBody SendMobileOtpRequest req) {
        otpService.sendOtp(req.getMobile(), OTPType.MOBILE);
        return "OTP sent to mobile";
    }

    @PostMapping("/verify-mobile-otp")
    public String verifyMobileOtp(@RequestBody VerifyOtpRequest req) {
        otpService.verifyOtp(req.getTarget(), req.getOtp(), OTPType.MOBILE);
        return "Mobile verified";
    }

    // -------- EMAIL --------
    @PostMapping("/send-email-otp")
    public String sendEmailOtp(@Valid @RequestBody SendEmailOtpRequest req) {
        otpService.sendOtp(req.getEmail(), OTPType.EMAIL);
        return "OTP sent to email";
    }

    @PostMapping("/verify-email-otp")
    public String verifyEmailOtp(@RequestBody VerifyOtpRequest req) {
        otpService.verifyOtp(req.getTarget(), req.getOtp(), OTPType.EMAIL);
        return "Email verified";
    }

    // -------- PASSWORD RESET --------
    @PostMapping("/send-password-reset-otp")
    public String sendPasswordResetOtp(@RequestBody SendOtpRequest req) {
        otpService.sendOtp(req.getTarget(), OTPType.PASSWORD_RESET);
        return "Password reset OTP sent";
    }

    @PostMapping("/verify-password-reset-otp")
    public String verifyPasswordResetOtp(@RequestBody VerifyOtpRequest req) {
        otpService.verifyOtp(req.getTarget(), req.getOtp(), OTPType.PASSWORD_RESET);
        return "Password reset OTP verified";
    }
}
