package com.athena.dto;

public record TopicDto(
        Long id,
        Long subjectId,
        String title,
        int orderIndex) {
}
