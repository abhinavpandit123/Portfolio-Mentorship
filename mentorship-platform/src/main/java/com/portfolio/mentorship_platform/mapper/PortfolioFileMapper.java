package com.portfolio.mentorship_platform.mapper;

import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.entity.PortfolioFile;

public class PortfolioFileMapper {

    private PortfolioFileMapper() {
    }

    public static PortfolioFileResponse toResponse(PortfolioFile file) {
        Long portfolioId = file.getPortfolio().getId();
        Long projectId = file.getProject() != null ? file.getProject().getId() : null;
        String downloadUrl = "/api/portfolios/" + portfolioId + "/files/" + file.getId() + "/download";

        return new PortfolioFileResponse(
                file.getId(),
                portfolioId,
                projectId,
                file.getOriginalFilename(),
                file.getContentType(),
                file.getFileSize(),
                file.getFileCategory().name(),
                downloadUrl,
                file.getUploadedAt()
        );
    }
}

