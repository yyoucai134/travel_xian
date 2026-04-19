package com.xian.travel.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ItineraryRequest(
        String name,
        @Min(1) int days,
        @Min(1) int people,
        @NotNull String budget,
        @NotEmpty List<String> interests,
        @NotNull String startDate,
        List<String> preferences,
        List<String> specialNeeds,
        List<DayItinerary> existingItinerary
) {
    public record DayItinerary(
            int day,
            List<Activity> activities
    ) {
    }

    public record Activity(
            String time,
            String activity,
            String description
    ) {
    }
}
