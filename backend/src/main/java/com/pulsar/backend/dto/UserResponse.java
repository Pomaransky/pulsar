package com.pulsar.backend.dto;

import com.pulsar.backend.model.User;
import com.pulsar.backend.model.UserBanType;
import com.pulsar.backend.model.UserRoleType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        boolean confirmed,
        boolean blocked,
        UserBanType banType,
        LocalDateTime banExpiresAt,
        UserRoleType role,
        String firstName,
        String lastName,
        String aboutMe,
        LocalDate birthDate,
        String avatarUrl,
        LocalDateTime createdAt) {
    // Maps User entity to a safe DTO without exposing the password
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isConfirmed(),
                user.isBlocked(),
                user.getBanType(),
                user.getBanExpiresAt(),
                user.getRole(),
                user.getFirstName(),
                user.getLastName(),
                user.getAboutMe(),
                user.getBirthDate(),
                user.getAvatarUrl(),
                user.getCreatedAt());
    }
}