package com.xian.travel.controller;

import com.xian.travel.service.MuseumDataSyncService;
import com.xian.travel.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/museums/sync")
public class MuseumSyncController {
    
    @Autowired
    private MuseumDataSyncService museumDataSyncService;
    
    /**
     * 手动触发从高德API同步博物馆数据
     * @return 同步结果
     */
    @PostMapping("/amap")
    public ApiResponse<?> syncFromAmap() {
        try {
            int syncCount = museumDataSyncService.syncMuseumsFromAmap();
            return ApiResponse.ok("同步成功，共同步 " + syncCount + " 个博物馆");
        } catch (Exception e) {
            return ApiResponse.fail(500, "同步失败: " + e.getMessage());
        }
    }
}