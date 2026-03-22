package com.myapp.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SendEmailOtpRequest {

    @NotBlank
    @Email(message = "Invalid email format")
    private String email;
}
