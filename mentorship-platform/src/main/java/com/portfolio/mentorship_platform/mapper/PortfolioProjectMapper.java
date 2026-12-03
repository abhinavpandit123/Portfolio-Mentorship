package com.portfolio.mentorship_platform.mapper;

import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.dto.ProjectResponse;
import com.portfolio.mentorship_platform.entity.PortfolioProject;

import java.util.List;

public class PortfolioProjectMapper {

    private PortfolioProjectMapper() {
    }

    public static ProjectResponse toResponse(PortfolioProject project) {
        List<PortfolioFileResponse> attachments = project.getAttachments()
                .stream()
                .map(PortfolioFileMapper::toResponse)
                .toList();

        return new ProjectResponse(
                project.getId(),
                project.getPortfolio().getId(),
                project.getTitle(),
                project.getDescription(),
                project.getToolsAndSkills(),
                attachments,
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}

