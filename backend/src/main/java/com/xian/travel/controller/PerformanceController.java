package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.domain.Performance;
import com.xian.travel.service.PerformanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performances")
public class PerformanceController {
    
    private final PerformanceService performanceService;
    
    @Autowired
    public PerformanceController(PerformanceService performanceService) {
        this.performanceService = performanceService;
    }
    
    @GetMapping
    public ApiResponse<List<Performance>> getPerformances() {
        List<Performance> performances = performanceService.getAllPerformances();
        return ApiResponse.ok(performances);
    }
}
