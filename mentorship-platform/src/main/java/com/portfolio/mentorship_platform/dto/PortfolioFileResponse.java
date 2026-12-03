package com.portfolio.mentorship_platform.dto;

import java.time.LocalDateTime;

public record PortfolioFileResponse(
        Long id,
        Long portfolioId,
        Long projectId,
        String originalFilename,
        String contentType,
        long fileSize,
        String fileCategory,
        String downloadUrl,
        LocalDateTime uploadedAt
) {
}

