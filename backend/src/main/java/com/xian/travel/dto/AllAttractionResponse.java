package com.xian.travel.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.xian.travel.domain.AllAttraction;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AllAttractionResponse(
        Long id,
        String gaodeId,
        String name,
        String type,
        String address,
        String district,      // adname
        Double longitude,
        Double latitude,
        String tel,
        String ticketPrice,
        String openTime,
        String description,
        String imageUrl       // ========== 新增 ==========
) {
    public static AllAttractionResponse from(AllAttraction attraction) {
        return new AllAttractionResponse(
                attraction.getId(),
                attraction.getGaodeId(),
                attraction.getName(),
                attraction.getType(),
                attraction.getAddress(),
                attraction.getAdname(),
                attraction.getLongitude(),
                attraction.getLatitude(),
                attraction.getTel(),
                attraction.getTicketPrice() != null ? attraction.getTicketPrice() : "暂未知",
                attraction.getOpenTime() != null ? attraction.getOpenTime() : "暂未知",
                attraction.getDescription(),
                attraction.getImageUrl()    // ========== 新增 ==========
        );
    }
}