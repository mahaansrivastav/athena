package com.athena.controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * A simple health-check endpoint used to confirm the backend is up and that the
 * frontend can reach it. This is the "walking skeleton" of our REST API.
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "app", "athena",
                "time", Instant.now().toString()
        );
    }
}
