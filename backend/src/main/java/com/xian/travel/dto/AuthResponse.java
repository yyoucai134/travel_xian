package com.xian.travel.dto;

import com.xian.travel.domain.User;

public record AuthResponse(
        String token,
        User user
) {
}