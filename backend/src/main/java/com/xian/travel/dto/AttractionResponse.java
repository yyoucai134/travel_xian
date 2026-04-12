package com.xian.travel.dto;

import com.xian.travel.domain.Attraction;
import com.xian.travel.domain.CrowdLevel;

import java.math.BigDecimal;

public record AttractionResponse(
        Long id,
        String name,
        String description,
        BigDecimal ticketPrice,
        String bookingNote,
        CrowdLevel crowdLevel
) {
    public static AttractionResponse from(Attraction a) {
        return new AttractionResponse(
                a.getId(),
                a.getName(),
                a.getDescription(),
                a.getTicketPrice(),
                a.getBookingNote(),
                a.getCrowdLevel()
        );
    }
}
