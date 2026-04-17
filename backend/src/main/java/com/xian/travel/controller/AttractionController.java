package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.dto.AttractionResponse;
import com.xian.travel.dto.TrafficConditionResponse;
import com.xian.travel.service.AttractionService;
import com.xian.travel.service.cache.AttractionCacheService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attractions/hot")
public class AttractionController {

    private final AttractionCacheService attractionCacheService;
    private final AttractionService attractionService;

    public AttractionController(
            AttractionCacheService attractionCacheService,
            AttractionService attractionService) {
        this.attractionCacheService = attractionCacheService;
        this.attractionService = attractionService;
    }

    /** 热门景点列表（带 Redis 缓存） */
    @GetMapping
    public ApiResponse<List<AttractionResponse>> list() {
        return ApiResponse.ok(attractionCacheService.listRankedCached());
    }

    /** 获取单个热门景点详情 */
    @GetMapping("/{id}")
    public ApiResponse<AttractionResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(attractionService.getById(id));
    }


}