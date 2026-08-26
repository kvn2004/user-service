package com.hostel.maintenance.user.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "fullName is required")
        @Size(min = 2, max = 100, message = "fullName must be between 2 and 100 characters")
        String fullName,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email,

        @NotBlank(message = "password is required")
        @Size(min = 8, max = 100, message = "password must be between 8 and 100 characters")
        String password,

        @NotBlank(message = "hostelBlock is required")
        @Size(max = 30, message = "hostelBlock must be at most 30 characters")
        String hostelBlock,

        @NotBlank(message = "roomNumber is required")
        @Size(max = 20, message = "roomNumber must be at most 20 characters")
        String roomNumber
) {}
