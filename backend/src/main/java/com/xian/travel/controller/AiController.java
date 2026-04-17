package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.dto.AiChatRequest;
import com.xian.travel.dto.PostGenerationRequest;
import com.xian.travel.dto.PostGenerationResponse;
import com.xian.travel.service.PostGenerationService;
import com.xian.travel.service.AiAssistantService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final PostGenerationService postGenerationService;
    private final AiAssistantService aiAssistantService;

    public AIController(PostGenerationService postGenerationService, AiAssistantService aiAssistantService) {
        this.postGenerationService = postGenerationService;
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/post")
    public ApiResponse<PostGenerationResponse> generateSocialPost(@RequestBody PostGenerationRequest request) {
        try {
            PostGenerationResponse response = postGenerationService.generatePost(request);
            return ApiResponse.ok(response);
        } catch (Exception e) {
            return ApiResponse.fail(500, "生成贴文失败: " + e.getMessage());
        }
    }

    @GetMapping("/test")
    public ApiResponse<Map<String, String>> test() {
        return ApiResponse.ok(Map.of("reply", "测试成功！这是一个简单测试。"));
    }

    @PostMapping(value = "/chat", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<Map<String, String>> chat(@RequestBody AiChatRequest request) {
        try {
            String response = aiAssistantService.chat(request.message(), request.history());
            return ApiResponse.ok(Map.of("reply", response));
        } catch (Exception e) {
            return ApiResponse.fail(500, "对话失败: " + e.getMessage());
        }
    }
}