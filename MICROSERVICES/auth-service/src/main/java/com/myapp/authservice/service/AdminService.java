package com.myapp.authservice.service;

import com.myapp.authservice.dto.AdminCreateUserRequest;

public interface AdminService {
    public void createInternalUser(AdminCreateUserRequest request);
}
