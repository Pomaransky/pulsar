package com.pulsar.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Current password is required")
        String currentPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 6, max = 100, message = "New password must be between 8 and 100 characters")
        String password,

        @NotBlank(message = "Password confirmation is required")
        String passwordConfirmation
) {}
