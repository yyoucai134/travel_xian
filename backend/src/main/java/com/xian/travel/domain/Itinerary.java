package com.xian.travel.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class Itinerary extends BaseEntity {
    private Long userId;
    private String name;
    private Integer days;
    private Integer people;
    private String budget;
    private LocalDateTime startDate;
    private String interests;
    private String preferences;
    private String specialNeeds;
    private String content;
}
