package com.xian.travel.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ItineraryActivity extends BaseEntity {
    private Long dayId;
    private String timeSlot;
    private String activity;
    private String description;
    private Integer sortOrder;
}
