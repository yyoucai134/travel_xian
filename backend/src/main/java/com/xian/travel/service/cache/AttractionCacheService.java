package com.xian.travel.service.cache;

import com.xian.travel.dto.AttractionResponse;
import com.xian.travel.service.AttractionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttractionCacheService {

    private final AttractionService attractionService;

    public AttractionCacheService(AttractionService attractionService) {
        this.attractionService = attractionService;
    }

    public List<AttractionResponse> listRankedCached() {
        // 直接返回数据库数据
        return attractionService.listRanked();
    }
}