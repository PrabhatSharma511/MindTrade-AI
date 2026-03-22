package com.myapp.authservice.impl;

import com.myapp.authservice.dto.*;
import com.myapp.authservice.entity.User;
import com.myapp.authservice.enums.ROLES;
import com.myapp.authservice.enums.STATUS;
import com.myapp.authservice.exception.AuthErrorCode;
import com.myapp.authservice.exception.AuthException;
import com.myapp.authservice.repository.UserRepository;
import com.myapp.authservice.security.JwtUtil;
import com.myapp.authservice.service.AuthService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, String> redisTemplate;
    private final JwtUtil jwtUtil;

    @Override
    public UserDto signupUser(SignupRequest request) {

        String emailKey = "VERIFIED:EMAIL:" + request.getEmail();
        String mobileKey = "VERIFIED:MOBILE:" + request.getMobileNumber();

        if (!"true".equals(redisTemplate.opsForValue().get(emailKey))) {
            throw new AuthException(AuthErrorCode.EMAIL_NOT_VERIFIED);
        }

        if (!"true".equals(redisTemplate.opsForValue().get(mobileKey))) {
            throw new AuthException(AuthErrorCode.MOBILE_NOT_VERIFIED);
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setUsername(request.getUsername());

        // 🔐 Hash password
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(ROLES.USER);
        user.setStatus(STATUS.ACTIVE);
        user.setIsEmailVerified(true);
        user.setIsMobileVerified(true);

        User savedUser = userRepository.save(user);

        redisTemplate.delete(emailKey);
        redisTemplate.delete(mobileKey);

//        ResponseEntity<UserDto> response = new ResponseEntity<>();
        return UserDto.builder()
                .email(savedUser.getEmail())
                .firstName(savedUser.getFirstName())
                .role(savedUser.getRole())
                .status(savedUser.getStatus())
                .build();
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthException(AuthErrorCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthException(AuthErrorCode.INVALID_CREDENTIALS);
        }

        if (user.getStatus() != STATUS.ACTIVE) {
            throw new AuthException(AuthErrorCode.USER_NOT_ACTIVE);
        }

        String token = jwtUtil.generateToken(user);
        return new LoginResponse(token);
    }

//    @Override
//    public void changePassword(ChangePasswordRequest request, HttpServletRequest httpRequest) {
//
//        String authHeader = httpRequest.getHeader("Authorization");
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//            throw new AuthException(AuthErrorCode.UNAUTHORIZED);
//        }
//
//        String token = authHeader.substring(7);
//
//        Claims claims = jwtUtil.validateToken(token);
//        Integer userId = claims.get("userId", Integer.class);
//        Integer tokenVersion = claims.get("tokenVersion", Integer.class);
//
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new AuthException(AuthErrorCode.USER_NOT_FOUND));
//
//        if (!tokenVersion.equals(user.getTokenVersion())) {
//            throw new AuthException(AuthErrorCode.UNAUTHORIZED);
//        }
//
//        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
//            throw new AuthException(AuthErrorCode.OLD_PASSWORD_INCORRECT);
//        }
//
//        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
//        user.setForcePasswordChange(false);
//
//        userRepository.save(user);
//    }

    @Override
    public void changePassword(ChangePasswordRequest request) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new AuthException(AuthErrorCode.UNAUTHORIZED);
        }

        Integer userId = (Integer) auth.getPrincipal();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException(AuthErrorCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new AuthException(AuthErrorCode.OLD_PASSWORD_INCORRECT);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setForcePasswordChange(false);

        // 🔐 invalidate old tokens
        user.setTokenVersion(user.getTokenVersion() + 1);

        userRepository.save(user);
    }



}


