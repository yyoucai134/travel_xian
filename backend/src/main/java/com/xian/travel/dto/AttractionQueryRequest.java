package com.xian.travel.dto;

public record AttractionQueryRequest(
        String region,   // 地区，如：长安区、雁塔区
        String name      // 景点名称关键词
) {}