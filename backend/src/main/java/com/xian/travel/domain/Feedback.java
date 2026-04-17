package com.xian.travel.domain;

import java.time.LocalDateTime;

public record Feedback(
        Long id,
        String type, // suggestion, complaint
        String name,
        String contact,
        String content,
        LocalDateTime createdAt
) {
}
