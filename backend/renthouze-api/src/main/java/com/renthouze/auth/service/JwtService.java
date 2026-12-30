package com.renthouze.auth.service;

import com.renthouze.user.entity.User;
import com.renthouze.user.entity.UserRole;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final Duration accessTokenTtl;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.issuer:renthouze-api}") String issuer,
            @Value("${app.jwt.access-token-ttl:PT15M}") String accessTokenTtl
    ) {

        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;

        try {
            this.accessTokenTtl = Duration.parse(accessTokenTtl);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "JWT access token duration must use ISO-8601 format.",
                    exception
            );
        }

        if (this.accessTokenTtl.isZero()
                || this.accessTokenTtl.isNegative()) {
            throw new IllegalArgumentException(
                    "JWT access token duration must be positive."
            );
        }
    }

    // Generate a signed JWT access token
    public String generateAccessToken(User user) {

        Instant now = Instant.now();
        Instant expiresAt = now.plus(accessTokenTtl);

        List<String> roles = user.getRoles()
                .stream()
                .map(UserRole::name)
                .sorted()
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .id(UUID.randomUUID().toString())
                .claim("email", user.getEmail())
                .claim("roles", roles)
                .build();

        JwsHeader headers = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(headers, claims)
        ).getTokenValue();
    }

    // Return the configured token lifetime in seconds
    public long getAccessTokenExpiresInSeconds() {
        return accessTokenTtl.toSeconds();
    }
}