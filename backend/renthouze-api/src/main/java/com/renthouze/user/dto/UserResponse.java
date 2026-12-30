
package com.renthouze.user.dto;

import com.renthouze.user.entity.UserRole;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserResponse(

        UUID id,

        String fullName,

        String email,

        String phoneNumber,

        Set<UserRole> roles,

        boolean enabled,

        Instant createdAt

) {
}
