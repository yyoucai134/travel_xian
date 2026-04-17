package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.domain.Museum;
import com.xian.travel.domain.MuseumSchedule;
import com.xian.travel.service.MuseumService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/museums")
public class MuseumController {
    
    @Autowired
    private MuseumService museumService;
    
    @GetMapping("/query")
    public ApiResponse<List<Museum>> queryMuseums(@RequestParam(name = "keyword") String keyword) {
        List<Museum> museums = museumService.searchMuseums(keyword);
        return ApiResponse.ok(museums);
    }
    
    @GetMapping("/search")
    public ApiResponse<List<Museum>> searchMuseums(@RequestParam(name = "keyword") String keyword) {
        List<Museum> museums = museumService.searchMuseums(keyword);
        return ApiResponse.ok(museums);
    }
    
    @GetMapping("/schedules")
    public ApiResponse<List<MuseumSchedule>> getSchedulesByMuseumId(@RequestParam Long museumId) {
        List<MuseumSchedule> schedules = museumService.getSchedulesByMuseumId(museumId);
        return ApiResponse.ok(schedules);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Museum> getMuseumById(@PathVariable Long id) {
        Museum museum = museumService.getMuseumById(id);
        if (museum == null) {
            return ApiResponse.fail(404, "博物馆不存在");
        }
        return ApiResponse.ok(museum);
    }
    
    @GetMapping
    public ApiResponse<List<Museum>> getAllMuseums() {
        List<Museum> museums = museumService.getAllMuseums();
        return ApiResponse.ok(museums);
    }
}
