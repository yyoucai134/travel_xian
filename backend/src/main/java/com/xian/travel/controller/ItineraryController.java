package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.domain.Itinerary;
import com.xian.travel.dto.ItineraryRequest;
import com.xian.travel.dto.ItineraryResponse;
import com.xian.travel.service.ItineraryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PostMapping("/save")
    public ApiResponse<Long> saveItinerary(
            @RequestBody ItineraryRequest request,
            HttpServletRequest httpRequest) {
        try {
            // 从请求中获取用户ID（这里需要根据实际的认证机制获取）
            // 假设通过JWT或会话存储了用户ID
            Long userId = (Long) httpRequest.getAttribute("userId");
            if (userId == null) {
                return ApiResponse.fail(401, "用户未登录");
            }

            ItineraryResponse response = itineraryService.generateItinerary(request);
            Long itineraryId = itineraryService.saveItinerary(userId, request.name(), request, response);
            return ApiResponse.ok(itineraryId);
        } catch (Exception e) {
            return ApiResponse.fail(500, "保存行程失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public ApiResponse<List<Itinerary>> getUserItineraries(HttpServletRequest httpRequest) {
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            if (userId == null) {
                return ApiResponse.fail(401, "用户未登录");
            }

            List<Itinerary> itineraries = itineraryService.getUserItineraries(userId);
            return ApiResponse.ok(itineraries);
        } catch (Exception e) {
            return ApiResponse.fail(500, "获取行程列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<ItineraryResponse> getItineraryDetails(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            if (userId == null) {
                return ApiResponse.fail(401, "用户未登录");
            }

            ItineraryResponse response = itineraryService.getItineraryDetails(id, userId);
            if (response == null) {
                return ApiResponse.fail(404, "行程不存在");
            }
            return ApiResponse.ok(response);
        } catch (Exception e) {
            return ApiResponse.fail(500, "获取行程详情失败: " + e.getMessage());
        }
    }
}
