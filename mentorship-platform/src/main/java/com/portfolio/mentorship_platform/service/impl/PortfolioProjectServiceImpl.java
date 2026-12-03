package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.CreateProjectRequest;
import com.portfolio.mentorship_platform.dto.PortfolioFileResponse;
import com.portfolio.mentorship_platform.dto.ProjectResponse;
import com.portfolio.mentorship_platform.dto.UpdateProjectRequest;
import com.portfolio.mentorship_platform.entity.Portfolio;
import com.portfolio.mentorship_platform.entity.PortfolioFile;
import com.portfolio.mentorship_platform.entity.PortfolioProject;
import com.portfolio.mentorship_platform.mapper.PortfolioProjectMapper;
import com.portfolio.mentorship_platform.repository.PortfolioProjectRepository;
import com.portfolio.mentorship_platform.service.PortfolioFileService;
import com.portfolio.mentorship_platform.service.PortfolioProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PortfolioProjectServiceImpl implements PortfolioProjectService {

    private final PortfolioProjectRepository projectRepository;
    private final PortfolioAccessHelper accessHelper;
    private final PortfolioFileService portfolioFileService;

    public PortfolioProjectServiceImpl(
            PortfolioProjectRepository projectRepository,
            PortfolioAccessHelper accessHelper,
            PortfolioFileService portfolioFileService) {
        this.projectRepository = projectRepository;
        this.accessHelper = accessHelper;
        this.portfolioFileService = portfolioFileService;
    }

    @Override
    @Transactional
    public ProjectResponse addProject(String email, Long portfolioId, CreateProjectRequest request) {
        Portfolio portfolio = accessHelper.findOwnedPortfolio(email, portfolioId);

        PortfolioProject project = new PortfolioProject(
                portfolio,
                request.title().trim(),
                request.description(),
                request.toolsAndSkills()
        );

        PortfolioProject saved = projectRepository.save(project);
        return PortfolioProjectMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getPortfolioProjects(String email, Long portfolioId) {
        accessHelper.findUserByEmail(email);
        accessHelper.findPortfolioById(portfolioId);

        return projectRepository.findAllByPortfolioIdOrderByCreatedAtDesc(portfolioId)
                .stream()
                .map(PortfolioProjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(String email, Long portfolioId, Long projectId) {
        accessHelper.findUserByEmail(email);
        PortfolioProject project = findProjectInPortfolio(portfolioId, projectId);
        return PortfolioProjectMapper.toResponse(project);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(
            String email,
            Long portfolioId,
            Long projectId,
            UpdateProjectRequest request) {

        accessHelper.findOwnedPortfolio(email, portfolioId);
        PortfolioProject project = findProjectInPortfolio(portfolioId, projectId);

        project.setTitle(request.title().trim());
        project.setDescription(request.description());
        project.setToolsAndSkills(request.toolsAndSkills());

        PortfolioProject updated = projectRepository.save(project);
        return PortfolioProjectMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteProject(String email, Long portfolioId, Long projectId) {
        accessHelper.findOwnedPortfolio(email, portfolioId);
        PortfolioProject project = findProjectInPortfolio(portfolioId, projectId);
        List<PortfolioFile> attachments = List.copyOf(project.getAttachments());

        projectRepository.delete(project);
        portfolioFileService.deletePhysicalFiles(attachments);
    }

    @Override
    @Transactional
    public PortfolioFileResponse addProjectAttachment(
            String email,
            Long portfolioId,
            Long projectId,
            MultipartFile file) {
        return portfolioFileService.uploadFile(email, portfolioId, projectId, file);
    }

    private PortfolioProject findProjectInPortfolio(Long portfolioId, Long projectId) {
        return projectRepository.findByIdAndPortfolioId(projectId, portfolioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found in this portfolio"
                ));
    }
}

