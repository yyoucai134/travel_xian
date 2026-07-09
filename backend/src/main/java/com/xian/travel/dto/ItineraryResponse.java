package com.xian.travel.dto;

import java.util.List;

public record ItineraryResponse(
        List<DayItinerary> days
) {
    public record DayItinerary(
            int day,
            List<Activity> activities,
            String weather
    ) {
    }

    public record Activity(
            String time,
            String activity,
            String description
    ) {
    }
}
