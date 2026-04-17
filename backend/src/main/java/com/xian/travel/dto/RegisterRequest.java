package com.xian.travel.dto;

public record RegisterRequest(
        String username,
        String password,
        String email
) {
}