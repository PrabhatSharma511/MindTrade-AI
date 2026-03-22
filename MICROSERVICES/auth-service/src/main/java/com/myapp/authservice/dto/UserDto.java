package com.myapp.authservice.dto;

import com.myapp.authservice.enums.ROLES;
import com.myapp.authservice.enums.STATUS;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDto {
    String firstName;
    String email;
    ROLES role;
    STATUS status;
}
