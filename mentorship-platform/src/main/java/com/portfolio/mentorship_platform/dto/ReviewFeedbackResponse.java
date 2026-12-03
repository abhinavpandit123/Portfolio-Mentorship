package com.portfolio.mentorship_platform.dto;

import com.portfolio.mentorship_platform.entity.ReviewFeedback;

import java.time.LocalDateTime;
import java.util.Map;

public record ReviewFeedbackResponse(
        Long id,
        Long reviewRequestId,
        Long mentorProfileId,
        Integer rating,
        String writtenFeedback,
        Map<String, Integer> categoryRatings,
        String strengths,
        String weaknesses,
        String improvementSuggestions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ReviewFeedbackResponse from(ReviewFeedback feedback) {
        return new ReviewFeedbackResponse(
                feedback.getId(),
                feedback.getReviewRequest().getId(),
                feedback.getMentor().getId(),
                feedback.getRating(),
                feedback.getWrittenFeedback(),
                Map.copyOf(feedback.getCategoryRatings()),
                feedback.getStrengths(),
                feedback.getWeaknesses(),
                feedback.getImprovementSuggestions(),
                feedback.getCreatedAt(),
                feedback.getUpdatedAt()
        );
    }
}
