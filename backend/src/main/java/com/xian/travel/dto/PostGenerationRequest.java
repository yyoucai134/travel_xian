package com.xian.travel.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record PostGenerationRequest(
        @NotEmpty String topic,
        @NotEmpty String platform,
        @NotEmpty String style,
        @NotEmpty String length,
        boolean includeImage
) {
}
