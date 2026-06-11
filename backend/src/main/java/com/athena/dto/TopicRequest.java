package com.athena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Incoming data to create or update a Topic. */
public record TopicRequest(
        @NotNull Long subjectId,
        @NotBlank String title,
        int orderIndex) {
}
