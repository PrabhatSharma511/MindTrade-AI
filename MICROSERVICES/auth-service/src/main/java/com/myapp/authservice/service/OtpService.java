package com.myapp.authservice.service;

import com.myapp.authservice.enums.OTPType;

public interface OtpService {
    void sendOtp(String target, OTPType type);
    void verifyOtp(String target, String otp, OTPType type);
}
