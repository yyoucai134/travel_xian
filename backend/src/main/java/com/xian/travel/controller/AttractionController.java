package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.dto.AttractionResponse;
import com.xian.travel.service.AttractionService;
import com.xian.travel.service.cache.AttractionCacheService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/attractions")
public class AttractionController {

    private final AttractionCacheService attractionCacheService;
    private final AttractionService attractionService;

    public AttractionController(
            AttractionCacheService attractionCacheService,
            AttractionService attractionService) {
        this.attractionCacheService = attractionCacheService;
        this.attractionService = attractionService;
    }

    /** 热门 / 排序列表（带 Redis 缓存骨架） */
    @GetMapping
    public ApiResponse<List<AttractionResponse>> list() {
        return ApiResponse.ok(attractionCacheService.listRankedCached());
    }

    @GetMapping("/{id}")
    public ApiResponse<AttractionResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(attractionService.getById(id));
    }
}
