package com.xian.travel.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AttractionTrafficResponse(
        Long id,
        String name,
        String address,
        String district,
        Double longitude,
        Double latitude,
        String status,        // 拥堵状态: 畅通, 缓行, 拥堵, 严重拥堵
        Double congestion,    // 拥堵指数
        Integer speed,        // 平均速度 km/h
        String description,   // 描述信息
        Boolean hasTrafficData // 是否有交通数据
) {}