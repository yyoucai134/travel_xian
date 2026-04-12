package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.dto.AiChatRequest;
import com.xian.travel.dto.ItineraryRequest;
import com.xian.travel.dto.ItineraryResponse;
import com.xian.travel.dto.PostGenerationRequest;
import com.xian.travel.dto.PostGenerationResponse;
import com.xian.travel.service.AiAssistantService;
import com.xian.travel.service.ItineraryService;
import com.xian.travel.service.PostGenerationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAssistantService aiAssistantService;
    private final ItineraryService itineraryService;
    private final PostGenerationService postGenerationService;

    public AiController(AiAssistantService aiAssistantService, ItineraryService itineraryService, PostGenerationService postGenerationService) {
        this.aiAssistantService = aiAssistantService;
        this.itineraryService = itineraryService;
        this.postGenerationService = postGenerationService;
    }

    /** 通用对话占位：后续可拆分为行程规划、美食识别文案等独立接口 */
    @PostMapping("/chat")
    public ApiResponse<Map<String, String>> chat(@Valid @RequestBody AiChatRequest request) {
        String reply = aiAssistantService.chat(request.message());
        return ApiResponse.ok(Map.of("reply", reply));
    }

    /** AI行程规划 */
    @PostMapping("/itinerary")
    public ApiResponse<ItineraryResponse> generateItinerary(@Valid @RequestBody ItineraryRequest request) {
        ItineraryResponse itinerary = itineraryService.generateItinerary(request);
        return ApiResponse.ok(itinerary);
    }

    /** AI贴文生成 */
    @PostMapping("/post")
    public ApiResponse<PostGenerationResponse> generatePost(@Valid @RequestBody PostGenerationRequest request) {
        PostGenerationResponse post = postGenerationService.generatePost(request);
        return ApiResponse.ok(post);
    }
}


