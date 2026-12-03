package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.CreateProjectRequest;
import com.portfolio.mentorship_platform.dto.ProjectResponse;
import com.portfolio.mentorship_platform.dto.UpdateProjectRequest;
import com.portfolio.mentorship_platform.entity.Portfolio;
import com.portfolio.mentorship_platform.entity.PortfolioProject;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.repository.PortfolioProjectRepository;
import com.portfolio.mentorship_platform.repository.PortfolioRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.service.PortfolioFileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortfolioProjectServiceImplTest {

    @Mock
    private PortfolioProjectRepository projectRepository;

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PortfolioFileService portfolioFileService;

    private PortfolioProjectServiceImpl projectService;
    private User owner;
    private User otherUser;
    private Portfolio portfolio;

    @BeforeEach
    void setUp() {
        PortfolioAccessHelper accessHelper = new PortfolioAccessHelper(userRepository, portfolioRepository);
        projectService = new PortfolioProjectServiceImpl(projectRepository, accessHelper, portfolioFileService);

        owner = new User("Alice", "alice@example.com", "hashed-pw");
        ReflectionTestUtils.setField(owner, "id", 1L);

        otherUser = new User("Bob", "bob@example.com", "hashed-pw");
        ReflectionTestUtils.setField(otherUser, "id", 2L);

        portfolio = new Portfolio(owner, "Backend Portfolio", "APIs", "Engineering");
        ReflectionTestUtils.setField(portfolio, "id", 10L);
    }

    @Test
    void addProject_byOwner_savesProject() {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));
        when(projectRepository.save(any(PortfolioProject.class))).thenAnswer(inv -> {
            PortfolioProject p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 50L);
            return p;
        });

        ProjectResponse response = projectService.addProject(
                "alice@example.com",
                10L,
                new CreateProjectRequest("Mentorship API", "JWT auth and file storage", "Java, Spring Boot, PostgreSQL")
        );

        assertEquals(50L, response.id());
        assertEquals(10L, response.portfolioId());
        assertEquals("Mentorship API", response.title());
        assertEquals("Java, Spring Boot, PostgreSQL", response.toolsAndSkills());
    }

    @Test
    void addProject_byNonOwner_throwsForbidden() {
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(otherUser));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                projectService.addProject(
                        "bob@example.com",
                        10L,
                        new CreateProjectRequest("Unauthorized", "Desc", "Java")
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void updateProject_byOwner_updatesFields() {
        PortfolioProject project = new PortfolioProject(portfolio, "Old", "Old desc", "Java");
        ReflectionTestUtils.setField(project, "id", 50L);

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));
        when(projectRepository.findByIdAndPortfolioId(50L, 10L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(PortfolioProject.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponse response = projectService.updateProject(
                "alice@example.com",
                10L,
                50L,
                new UpdateProjectRequest("New Title", "New desc", "Java, Docker")
        );

        assertEquals("New Title", response.title());
        assertEquals("Java, Docker", response.toolsAndSkills());
    }

    @Test
    void deleteProject_byOwner_deletesProjectAndAttachments() {
        PortfolioProject project = new PortfolioProject(portfolio, "Title", "Desc", "Java");
        ReflectionTestUtils.setField(project, "id", 50L);

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));
        when(projectRepository.findByIdAndPortfolioId(50L, 10L)).thenReturn(Optional.of(project));

        projectService.deleteProject("alice@example.com", 10L, 50L);

        verify(projectRepository).delete(project);
        verify(portfolioFileService).deletePhysicalFiles(List.of());
    }
}

