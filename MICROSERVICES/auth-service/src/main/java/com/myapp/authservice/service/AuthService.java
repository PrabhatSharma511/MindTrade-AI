package com.myapp.authservice.service;

import com.myapp.authservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {

    UserDto signupUser(SignupRequest signupRequest);
    LoginResponse login(LoginRequest request);
    void changePassword(ChangePasswordRequest request);
}
