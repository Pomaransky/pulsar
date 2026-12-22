package com.pulsar.backend.service;

import com.pulsar.backend.dto.ChangePasswordRequest;
import com.pulsar.backend.dto.LoginRequest;
import com.pulsar.backend.dto.RegisterRequest;
import com.pulsar.backend.dto.UserResponse;
import com.pulsar.backend.exception.LocalizedException;
import com.pulsar.backend.model.User;
import com.pulsar.backend.model.UserBanType;
import com.pulsar.backend.model.UserRoleType;
import com.pulsar.backend.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    private static final DateTimeFormatter BAN_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw LocalizedException.badRequest("auth.emailInUse");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw LocalizedException.badRequest("auth.usernameTaken");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(UserRoleType.AUTHENTICATED)
                .confirmed(true)
                .blocked(false)
                .build();

        return UserResponse.fromEntity(userRepository.save(user));
    }

    public UserResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.identifier(), request.password())
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, httpRequest, httpResponse);

            return UserResponse.fromEntity((User) authentication.getPrincipal());
        } catch (LockedException e) {
            handleLockedUser(request.identifier());
            throw LocalizedException.forbidden("auth.accountBlocked");
        } catch (AuthenticationException e) {
            throw LocalizedException.unauthorized("auth.invalidCredentials");
        }
    }

    public void changePassword(ChangePasswordRequest request, User currentUser) {
        if (currentUser == null) {
            throw LocalizedException.unauthorized("auth.notAuthenticated");
        }
        if (!request.password().equals(request.passwordConfirmation())) {
            throw LocalizedException.badRequest("auth.passwordsDoNotMatch");
        }
        if (!passwordEncoder.matches(request.currentPassword(), currentUser.getPassword())) {
            throw LocalizedException.badRequest("auth.currentPasswordIncorrect");
        }
        if (passwordEncoder.matches(request.password(), currentUser.getPassword())) {
            throw LocalizedException.badRequest("auth.samePassword");
        }

        currentUser.setPassword(passwordEncoder.encode(request.password()));
        userRepository.save(currentUser);
    }

    private void handleLockedUser(String identifier) {
        userRepository.findByEmail(identifier)
                .or(() -> userRepository.findByUsername(identifier))
                .filter(u -> u.getBanType() == UserBanType.TIME && u.getBanExpiresAt() != null)
                .ifPresent(u -> {
                    String formattedDate = u.getBanExpiresAt().format(BAN_DATE_FORMATTER);
                    throw LocalizedException.forbidden("auth.accountTempBanned", formattedDate);
                });
    }
}
