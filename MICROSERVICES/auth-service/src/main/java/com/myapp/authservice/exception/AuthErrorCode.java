package com.myapp.authservice.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum AuthErrorCode {

    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Missing or Invalid Authorization"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid credentials"),
    USER_NOT_ACTIVE(HttpStatus.FORBIDDEN, "User not active"),
    OLD_PASSWORD_INCORRECT(HttpStatus.UNAUTHORIZED,"Old Password is incorrect"),
    
    OTP_INVALID(HttpStatus.BAD_REQUEST, "Invalid OTP"),
    OTP_EXPIRED(HttpStatus.GONE, "OTP expired"),
    OTP_EXPIRED_NOT_FOUND(HttpStatus.GONE,"OTP is expired or not found in store"),
    OTP_ALREADY_VERIFIED(HttpStatus.CONFLICT, "OTP already verified"),

    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email already exists"),
    USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "Username already exists"),
    MOBILE_NOT_VERIFIED(HttpStatus.UNPROCESSABLE_ENTITY,"Mobile Not Verified"),
    EMAIL_NOT_VERIFIED(HttpStatus.UNPROCESSABLE_ENTITY,"Email Not Verified");
    private final HttpStatus status;
    private final String message;

}
