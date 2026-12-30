
package com.renthouze.controller;

import com.renthouze.dto.HealthResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public HealthResponse health() {

        return new HealthResponse(
                "UP",
                "renthouze-api",
                "RentHouze backend is running!",
                Instant.now()
        );
    }
}
