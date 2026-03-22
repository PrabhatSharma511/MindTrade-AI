package com.myapp.authservice.entity;

import com.myapp.authservice.enums.ROLES;
import com.myapp.authservice.enums.STATUS;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "email"),
                @UniqueConstraint(columnNames = "mobileNumber"),
                @UniqueConstraint(columnNames = "username")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String firstName;
    private String lastName;

    @Email
    @NotBlank
    private String email;

    private Boolean isEmailVerified = false;

    @Pattern(regexp = "\\d{10}",message = "Mobile Number should be of 10 digits")
    private String mobileNumber;

    private Boolean isMobileVerified = false;

    @NotBlank
    private String username;

    @NotBlank
    private String password; // hashed password only

    @Enumerated(EnumType.STRING)
    private ROLES role = ROLES.USER;

    @Enumerated(EnumType.STRING)
    private STATUS status = STATUS.PENDING_VERIFICATION;

    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private Boolean forcePasswordChange = false;

    @Column(nullable = false)
    private Integer tokenVersion = 0;

}

