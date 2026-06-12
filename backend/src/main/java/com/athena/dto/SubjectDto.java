package com.athena.dto;

/** What we send back for a Subject (no owner/internal fields leaked). */
public record SubjectDto(
        Long id,
        String title,
        String description) {
}
