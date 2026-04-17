package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.dto.PostGenerationRequest;
import com.xian.travel.dto.PostGenerationResponse;
import com.xian.travel.dto.PostOptimizationRequest;
import com.xian.travel.service.AIService;
import com.xian.travel.service.PostGenerationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;
    private final PostGenerationService postGenerationService;

    public AIController(AIService aiService, PostGenerationService postGenerationService) {
        this.aiService = aiService;
        this.postGenerationService = postGenerationService;
    }

    // 生成旅游贴文
    @PostMapping("/generate-post")
    public ApiResponse<String> generatePost(@RequestParam String topic, @RequestParam String style, @RequestParam String length) {
        try {
            String post = aiService.generatePost(topic, style, length);
            return ApiResponse.ok(post);
        } catch (Exception e) {
            return ApiResponse.fail(500, "生成贴文失败: " + e.getMessage());
        }
    }

    // 优化现有贴文
    @PostMapping("/optimize-post")
    public ApiResponse<String> optimizePost(@RequestBody PostOptimizationRequest request) {
        try {
            String optimizedPost = aiService.optimizePost(request.content(), request.style());
            return ApiResponse.ok(optimizedPost);
        } catch (Exception e) {
            return ApiResponse.fail(500, "优化贴文失败: " + e.getMessage());
        }
    }

    // 智能问答
    @PostMapping("/chat")
    public ApiResponse<java.util.Map<String, String>> chat(@RequestBody java.util.Map<String, String> request) {
        try {
            String message = request.get("message");
            if (message == null || message.isEmpty()) {
                return ApiResponse.fail(400, "消息不能为空");
            }
            String response = aiService.chat(message);
            java.util.Map<String, String> result = new java.util.HashMap<>();
            result.put("reply", response);
            return ApiResponse.ok(result);
        } catch (Exception e) {
            return ApiResponse.fail(500, "问答失败: " + e.getMessage());
        }
    }

    // 生成社交媒体贴文
    @PostMapping("/post")
    public ApiResponse<PostGenerationResponse> generateSocialPost(@RequestBody PostGenerationRequest request) {
        try {
            PostGenerationResponse response = postGenerationService.generatePost(request);
            return ApiResponse.ok(response);
        } catch (Exception e) {
            return ApiResponse.fail(500, "生成贴文失败: " + e.getMessage());
        }
    }
}
