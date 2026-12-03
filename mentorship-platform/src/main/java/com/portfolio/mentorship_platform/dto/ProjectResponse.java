package com.portfolio.mentorship_platform.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
        Long id,
        Long portfolioId,
        String title,
        String description,
        String toolsAndSkills,
        List<PortfolioFileResponse> attachments,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

