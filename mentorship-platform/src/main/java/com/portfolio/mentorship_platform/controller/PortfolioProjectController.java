package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.CreateProjectRequest;
import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.dto.ProjectResponse;
import com.portfolio.mentorship_platform.dto.UpdateProjectRequest;
import com.portfolio.mentorship_platform.service.PortfolioProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/portfolios/{portfolioId}/projects")
public class PortfolioProjectController {

    private final PortfolioProjectService projectService;

    public PortfolioProjectController(PortfolioProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse addProject(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @Valid @RequestBody CreateProjectRequest request) {
        return projectService.addProject(user.getUsername(), portfolioId, request);
    }

    @GetMapping
    public List<ProjectResponse> getPortfolioProjects(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId) {
        return projectService.getPortfolioProjects(user.getUsername(), portfolioId);
    }

    @GetMapping("/{projectId}")
    public ProjectResponse getProjectById(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @PathVariable Long projectId) {
        return projectService.getProjectById(user.getUsername(), portfolioId, projectId);
    }

    @PutMapping("/{projectId}")
    public ProjectResponse updateProject(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request) {
        return projectService.updateProject(user.getUsername(), portfolioId, projectId, request);
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @PathVariable Long projectId) {
        projectService.deleteProject(user.getUsername(), portfolioId, projectId);
    }

    @PostMapping(value = "/{projectId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PortfolioFileResponse addProjectAttachment(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @PathVariable Long projectId,
            @RequestParam("file") MultipartFile file) {
        return projectService.addProjectAttachment(user.getUsername(), portfolioId, projectId, file);
    }
}

