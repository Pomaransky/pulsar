package com.pulsar.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "{validation.emailOrUsername.required}")
        String identifier,

        @NotBlank(message = "{validation.password.required}")
        String password
) {}