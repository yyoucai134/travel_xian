package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.service.FacilityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 设施控制器
 */
@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    @Resource
    private FacilityService facilityService;

    /**
     * 获取附近设施
     * @param latitude 纬度
     * @param longitude 经度
     * @param type 设施类型：toilet（卫生间）、parking（停车场）、hospital（医院）
     * @return 附近设施列表
     */
    @GetMapping("/nearby")
    public ApiResponse<?> getNearbyFacilities(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam String type) {
        try {
            return ApiResponse.ok(facilityService.getNearbyFacilities(latitude, longitude, type));
        } catch (IllegalArgumentException e) {
            return ApiResponse.fail(400, e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail(500, e.getMessage());
        }
    }
}
