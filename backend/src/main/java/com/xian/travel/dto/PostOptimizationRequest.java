package com.xian.travel.dto;

import jakarta.validation.constraints.NotEmpty;

public record PostOptimizationRequest(
        @NotEmpty String content,
        @NotEmpty String style
) {
}