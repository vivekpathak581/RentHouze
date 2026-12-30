package com.renthouze.dto;

import java.time.Instant;

public record HealthResponse(
        String status,
        String application,
        String message,
        Instant timestamp
) {
}
