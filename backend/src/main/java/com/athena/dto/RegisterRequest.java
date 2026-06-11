package com.athena.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Incoming data for registration. A Java "record" is a concise, immutable data
 * carrier - perfect for request/response objects. The annotations validate input
 * automatically before the controller runs.
 */
public record RegisterRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password) {
}
