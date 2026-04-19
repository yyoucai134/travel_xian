package com.xian.travel.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ItineraryDay extends BaseEntity {
    private Long itineraryId;
    private Integer dayNumber;
    private String weather;
}
