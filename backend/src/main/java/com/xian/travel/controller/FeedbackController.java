package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.domain.Feedback;
import com.xian.travel.dto.FeedbackRequest;
import com.xian.travel.service.FeedbackService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ApiResponse<Feedback> submitFeedback(@RequestBody FeedbackRequest request) {
        Feedback feedback = feedbackService.createFeedback(request);
        return ApiResponse.ok(feedback);
    }

    @GetMapping
    public ApiResponse<List<Feedback>> getAllFeedbacks() {
        List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
        return ApiResponse.ok(feedbacks);
    }

    @GetMapping("/type/{type}")
    public ApiResponse<List<Feedback>> getFeedbacksByType(@PathVariable String type) {
        List<Feedback> feedbacks = feedbackService.getFeedbacksByType(type);
        return ApiResponse.ok(feedbacks);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteFeedback(@PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return ApiResponse.ok();
    }
}
