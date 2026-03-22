package com.myapp.authservice.impl;

import com.myapp.authservice.dto.AdminCreateUserRequest;
import com.myapp.authservice.entity.User;
import com.myapp.authservice.enums.ROLES;
import com.myapp.authservice.enums.STATUS;
import com.myapp.authservice.repository.UserRepository;
import com.myapp.authservice.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void createInternalUser(AdminCreateUserRequest request) {

        if (request.getRole() == ROLES.USER) {
            throw new RuntimeException("USER cannot be created via admin API");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());

        String tempPassword = "Temp@123"; // generate properly later
        user.setPassword(passwordEncoder.encode(tempPassword));

        user.setRole(request.getRole());
        user.setStatus(STATUS.ACTIVE);

        user.setIsEmailVerified(true);
        user.setIsMobileVerified(true);
        user.setForcePasswordChange(true);


        userRepository.save(user);

        // TODO: send email with temp password
    }
}
