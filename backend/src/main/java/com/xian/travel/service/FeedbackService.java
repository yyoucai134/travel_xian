package com.xian.travel.service;

import com.xian.travel.domain.Feedback;
import com.xian.travel.dto.FeedbackRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class FeedbackService {

    private final List<Feedback> feedbacks = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Feedback createFeedback(FeedbackRequest request) {
        Feedback feedback = new Feedback(
                idGenerator.getAndIncrement(),
                request.type(),
                request.name(),
                request.contact(),
                request.content(),
                LocalDateTime.now()
        );
        feedbacks.add(feedback);
        return feedback;
    }

    public List<Feedback> getAllFeedbacks() {
        return feedbacks;
    }

    public List<Feedback> getFeedbacksByType(String type) {
        return feedbacks.stream()
                .filter(feedback -> feedback.type().equals(type))
                .toList();
    }

    public void deleteFeedback(Long id) {
        feedbacks.removeIf(feedback -> feedback.id().equals(id));
    }
}
