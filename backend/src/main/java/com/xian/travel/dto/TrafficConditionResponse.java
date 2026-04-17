package com.xian.travel.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TrafficConditionResponse(
        String attractionName,
        String address,
        String status,        // 拥堵状态: 畅通, 缓行, 拥堵, 严重拥堵
        Double congestion,    // 拥堵指数 (0-1 或更大)
        Integer speed,        // 平均速度 km/h
        String description    // 描述信息
) {}