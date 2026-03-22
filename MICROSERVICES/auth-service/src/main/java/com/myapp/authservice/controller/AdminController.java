package com.myapp.authservice.controller;

import com.myapp.authservice.dto.AdminCreateUserRequest;
import com.myapp.authservice.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/users")
    public void createInternalUser(@RequestBody AdminCreateUserRequest request) {
        adminService.createInternalUser(request);
    }
}
