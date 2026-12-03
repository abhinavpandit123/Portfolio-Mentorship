package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.CreateProjectRequest;
import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.dto.ProjectResponse;
import com.portfolio.mentorship_platform.dto.UpdateProjectRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PortfolioProjectService {

    ProjectResponse addProject(String email, Long portfolioId, CreateProjectRequest request);

    List<ProjectResponse> getPortfolioProjects(String email, Long portfolioId);

    ProjectResponse getProjectById(String email, Long portfolioId, Long projectId);

    ProjectResponse updateProject(String email, Long portfolioId, Long projectId, UpdateProjectRequest request);

    void deleteProject(String email, Long portfolioId, Long projectId);

    PortfolioFileResponse addProjectAttachment(String email, Long portfolioId, Long projectId, MultipartFile file);
}

