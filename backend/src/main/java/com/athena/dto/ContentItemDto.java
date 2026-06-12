package com.athena.dto;

import com.athena.model.ContentType;

public record ContentItemDto(
        Long id,
        Long topicId,
        String title,
        String kind,
        ContentType contentType,
        String content,
        int orderIndex) {
}
