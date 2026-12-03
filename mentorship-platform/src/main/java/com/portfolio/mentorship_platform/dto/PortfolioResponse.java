package com.portfolio.mentorship_platform.dto;

import java.time.LocalDateTime;

public record PortfolioResponse(
        Long id,
        Long ownerId,
        String ownerName,
        String ownerEmail,
        String title,
        String description,
        String category,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

