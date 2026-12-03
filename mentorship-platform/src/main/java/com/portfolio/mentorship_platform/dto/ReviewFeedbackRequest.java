package com.portfolio.mentorship_platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record ReviewFeedbackRequest(
        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 5, message = "Rating must be at most 5")
        Integer rating,

        @Size(max = 5000, message = "Written feedback must be at most 5000 characters")
        String writtenFeedback,

        Map<@Size(max = 100, message = "Category name is too long") String,
            @Min(value = 1, message = "Category rating must be at least 1")
            @Max(value = 5, message = "Category rating must be at most 5") Integer> categoryRatings,

        @Size(max = 3000, message = "Strengths must be at most 3000 characters")
        String strengths,

        @Size(max = 3000, message = "Weaknesses must be at most 3000 characters")
        String weaknesses,

        @Size(max = 3000, message = "Improvement suggestions must be at most 3000 characters")
        String improvementSuggestions
) {
}
