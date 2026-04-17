package com.xian.travel.dto;

public record FeedbackRequest(
        String type,
        String name,
        String contact,
        String content
) {
}
