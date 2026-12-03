package com.portfolio.mentorship_platform.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReviewRequest(
        @NotNull(message = "Portfolio is required")
        Long portfolioId,

        @NotNull(message = "Mentor is required")
        Long mentorProfileId,

        @Size(max = 3000, message = "Description must be at most 3000 characters")
        String description
) {
}
