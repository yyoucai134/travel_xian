package com.xian.travel.dto;

public record CommentRequest(
        String author,
        String content
) {
}