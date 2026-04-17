package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.service.AllAttractionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final AllAttractionService allAttractionService;

    public SyncController(AllAttractionService allAttractionService) {
        this.allAttractionService = allAttractionService;
    }

    /**
     * 同步西安所有景点到数据库
     */
    @PostMapping("/attractions")
    public ApiResponse<String> syncAttractions(@RequestParam(defaultValue = "西安") String region) {
        int count = allAttractionService.syncFromAmap(region);
        return ApiResponse.ok("成功同步 " + count + " 条景点数据");
    }

    /**
     * 为所有缺少描述的景点生成描述（只更新描述，不覆盖门票和开放时间）
     */
    @PostMapping("/generate-descriptions")
    public ApiResponse<String> generateMissingDescriptions() {
        int count = allAttractionService.generateMissingDescriptions();
        return ApiResponse.ok("成功为 " + count + " 个景点生成描述");
    }

    /**
     * 为单个景点生成描述
     */
    @PostMapping("/generate-description/{id}")
    public ApiResponse<String> generateDescriptionForAttraction(@PathVariable Long id) {
        String description = allAttractionService.generateDescriptionForId(id);
        if (description == null) {
            return ApiResponse.fail(404, "景点不存在");
        }
        return ApiResponse.ok("生成成功: " + description);
    }
}