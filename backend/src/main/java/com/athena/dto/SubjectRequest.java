package com.athena.dto;

import jakarta.validation.constraints.NotBlank;

/** Incoming data to create or update a Subject. */
public record SubjectRequest(
        @NotBlank String title,
        String description) {
}
