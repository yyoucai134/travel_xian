package com.xian.travel.dto;

public record CommunityPostRequest(
        String title,
        String content,
        String author,
        String image
) {
}
