package com.myapp.authservice.bootstrap;

import com.myapp.authservice.entity.User;
import com.myapp.authservice.enums.ROLES;
import com.myapp.authservice.enums.STATUS;
import com.myapp.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
@RequiredArgsConstructor
public class AdminBootstrap {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void createAdminIfNotExists() {

        boolean adminExists = userRepository.existsByRole(ROLES.ADMIN);

        if (!adminExists) {
            User admin = new User();
            admin.setFirstName("System");
            admin.setLastName("Admin");
            admin.setEmail("admin@mytradingapp.com");
            admin.setUsername("admin");
            admin.setMobileNumber("9999999999");
            admin.setForcePasswordChange(true);


            admin.setPassword(passwordEncoder.encode("Admin@123")); // change later
            admin.setRole(ROLES.ADMIN);
            admin.setStatus(STATUS.ACTIVE);

            admin.setIsEmailVerified(true);
            admin.setIsMobileVerified(true);

            userRepository.save(admin);
        }
    }
}
