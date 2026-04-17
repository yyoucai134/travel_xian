package com.xian.travel.dto;

public record LoginRequest(
        String username,
        String password
) {
}