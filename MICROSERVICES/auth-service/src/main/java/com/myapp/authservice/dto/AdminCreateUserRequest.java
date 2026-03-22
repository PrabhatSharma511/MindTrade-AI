package com.myapp.authservice.dto;

import com.myapp.authservice.enums.ROLES;
import lombok.Data;

@Data
public class AdminCreateUserRequest {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String mobileNumber;
    private ROLES role; // MANAGER / COMPLIANCE_OFFICER
}
