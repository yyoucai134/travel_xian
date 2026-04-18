package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.dto.ItineraryRequest;
import com.xian.travel.dto.ItineraryResponse;
import com.xian.travel.service.ItineraryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/itinerary")
public class ItineraryController {

    private final ItineraryService itineraryService;

    public ItineraryController(ItineraryService itineraryService) {
        this.itineraryService = itineraryService;
    }

    @PostMapping("/generate")
    public ApiResponse<ItineraryResponse> generateItinerary(@Valid @RequestBody ItineraryRequest request) {
        try {
            ItineraryResponse response = itineraryService.generateItinerary(request);
            return ApiResponse.ok(response);
        } catch (Exception e) {
            return ApiResponse.fail(500, "生成行程失败: " + e.getMessage());
        }
    }

    @PostMapping("/modify")
    public ApiResponse<ItineraryResponse> modifyItinerary(@RequestBody ItineraryRequest request) {
        try {
            ItineraryResponse response = itineraryService.modifyItinerary(request);
            return ApiResponse.ok(response);
        } catch (Exception e) {
            return ApiResponse.fail(500, "修改行程失败: " + e.getMessage());
        }
    }
}