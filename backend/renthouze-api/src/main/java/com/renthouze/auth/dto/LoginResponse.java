package com.renthouze.auth.dto;

import com.renthouze.user.dto.UserResponse;

public record LoginResponse(

        String accessToken,

        String tokenType,

        long expiresInSeconds,

        UserResponse user

) {
}