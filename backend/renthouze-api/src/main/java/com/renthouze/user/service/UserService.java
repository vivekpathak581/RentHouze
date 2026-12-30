
package com.renthouze.user.service;

import com.renthouze.user.dto.UserRegistrationRequest;
import com.renthouze.user.dto.UserResponse;
import com.renthouze.user.entity.User;
import com.renthouze.user.entity.UserRole;
import com.renthouze.user.repository.UserRepository;

import com.renthouze.exception.EmailAlreadyExistsException;
import com.renthouze.exception.AdminRoleNotAllowedException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(UserRegistrationRequest request) {

        // 1. Normalize the email address
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 2. Check whether email already exists
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(
                    "An account with this email already exists."
            );
        }

        // 3. Prevent public ADMIN registration
        if (request.roles().contains(UserRole.ADMIN)) {
            throw new AdminRoleNotAllowedException(
                    "ADMIN role cannot be assigned during public registration."
            );
        }

        // 4. Hash the password
        String hashedPassword =
                passwordEncoder.encode(request.password());

        // 5. Normalize optional phone number
        String phoneNumber = request.phoneNumber();

        if (phoneNumber != null) {
            phoneNumber = phoneNumber.trim();

            if (phoneNumber.isEmpty()) {
                phoneNumber = null;
            }
        }

        // 6. Create a new User entity
        User user = new User(
                request.fullName().trim(),
                email,
                hashedPassword,
                phoneNumber
        );

        // 7. Assign the permitted roles
        request.roles().forEach(user::addRole);

        // 8. Save the user in PostgreSQL and flush changes immediately
        User savedUser = userRepository.saveAndFlush(user);

        // 9. Return a safe response DTO
        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                Set.copyOf(savedUser.getRoles()),
                savedUser.isEnabled(),
                savedUser.getCreatedAt()
        );
    }
}
