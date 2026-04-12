package com.xian.travel.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ItineraryRequest(
        @Min(1) int days,
        @NotEmpty List<String> interests,
        @NotNull String budget,
        @NotNull String startDate
) {
}
