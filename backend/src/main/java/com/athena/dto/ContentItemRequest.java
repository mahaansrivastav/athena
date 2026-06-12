package com.athena.dto;

import com.athena.model.ContentType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Incoming data to create or update a ContentItem (a note/chapter/lesson). */
public record ContentItemRequest(
        @NotNull Long topicId,
        @NotBlank String title,
        @NotBlank String kind,
        @NotNull ContentType contentType,
        @NotBlank String content,
        int orderIndex) {
}
