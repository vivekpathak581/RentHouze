package com.renthouze.auth.service;

import com.renthouze.auth.dto.LoginRequest;
import com.renthouze.auth.dto.LoginResponse;
import com.renthouze.exception.InvalidCredentialsException;
import com.renthouze.user.dto.UserResponse;
import com.renthouze.user.entity.User;
import com.renthouze.user.repository.UserRepository;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        // 1. Normalize the email address
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 2. Find the user and verify credentials
        User user = userRepository.findByEmail(email)
                .filter(User::isEnabled)
                .filter(existingUser ->
                        passwordEncoder.matches(
                                request.password(),
                                existingUser.getPasswordHash()
                        )
                )
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid email or password."
                        )
                );

        // 3. Generate a signed JWT access token
        String accessToken =
                jwtService.generateAccessToken(user);

        // 4. Create a safe user response
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                Set.copyOf(user.getRoles()),
                user.isEnabled(),
                user.getCreatedAt()
        );

        // 5. Return the login response
        return new LoginResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessTokenExpiresInSeconds(),
                userResponse
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UUID userId) {

        User user = userRepository.findById(userId)
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "User account is unavailable."
                        )
                );

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                Set.copyOf(user.getRoles()),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}