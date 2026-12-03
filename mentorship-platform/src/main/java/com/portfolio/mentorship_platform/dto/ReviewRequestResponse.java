package com.portfolio.mentorship_platform.dto;

import com.portfolio.mentorship_platform.entity.PortfolioReviewRequest;

import java.time.LocalDateTime;

public record ReviewRequestResponse(
        Long id,
        Long portfolioId,
        String portfolioTitle,
        Long requesterId,
        String requesterName,
        Long mentorProfileId,
        String mentorName,
        String description,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ReviewRequestResponse from(PortfolioReviewRequest request) {
        return new ReviewRequestResponse(
                request.getId(),
                request.getPortfolio().getId(),
                request.getPortfolio().getTitle(),
                request.getRequester().getId(),
                request.getRequester().getName(),
                request.getMentor().getId(),
                request.getMentor().getUser().getName(),
                request.getDescription(),
                request.getStatus().name(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
