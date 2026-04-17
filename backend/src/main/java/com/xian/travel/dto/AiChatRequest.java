package com.xian.travel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AiChatRequest(
        @NotBlank @Size(max = 4000) String message,
        List<ChatMessage> history
) {
    public AiChatRequest(@NotBlank @Size(max = 4000) String message) {
        this(message, List.of());
    }

    public record ChatMessage(String role, String content) {}
}