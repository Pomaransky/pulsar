package com.pulsar.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "{validation.currentPassword.required}")
        String currentPassword,

        @NotBlank(message = "{validation.newPassword.required}")
        @Size(min = 8, max = 64, message = "{validation.password.size}")
        String password,

        @NotBlank(message = "{validation.passwordConfirmation.required}")
        String passwordConfirmation
) {}
