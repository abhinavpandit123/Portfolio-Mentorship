package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.CreatePortfolioRequest;
import com.portfolio.mentorship_platform.dto.PortfolioResponse;
import com.portfolio.mentorship_platform.dto.UpdatePortfolioRequest;
import com.portfolio.mentorship_platform.entity.Portfolio;
import com.portfolio.mentorship_platform.entity.User;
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
class PortfolioServiceImplTest {

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PortfolioFileService portfolioFileService;

    private PortfolioServiceImpl portfolioService;
    private User owner;
    private User otherUser;

    @BeforeEach
    void setUp() {
        PortfolioAccessHelper accessHelper = new PortfolioAccessHelper(userRepository, portfolioRepository);
        portfolioService = new PortfolioServiceImpl(portfolioRepository, accessHelper, portfolioFileService);

        owner = new User("Alice", "alice@example.com", "hashed-pw");
        ReflectionTestUtils.setField(owner, "id", 1L);

        otherUser = new User("Bob", "bob@example.com", "hashed-pw");
        ReflectionTestUtils.setField(otherUser, "id", 2L);
    }

    @Test
    void createPortfolio_persistsAndReturnsResponse() {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.save(any(Portfolio.class))).thenAnswer(inv -> {
            Portfolio p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 10L);
            return p;
        });

        PortfolioResponse response = portfolioService.createPortfolio(
                "alice@example.com",
                new CreatePortfolioRequest("Backend Showcase", "Microservices and APIs", "Software Engineering")
        );

        assertEquals(10L, response.id());
        assertEquals(1L, response.ownerId());
        assertEquals("Backend Showcase", response.title());
        assertEquals("Software Engineering", response.category());
    }

    @Test
    void updatePortfolio_byNonOwner_throwsForbidden() {
        Portfolio portfolio = new Portfolio(owner, "Title", "Desc", "Design");
        ReflectionTestUtils.setField(portfolio, "id", 10L);

        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(otherUser));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                portfolioService.updatePortfolio(
                        "bob@example.com",
                        10L,
                        new UpdatePortfolioRequest("Hacked", "Desc", "Design")
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(portfolioRepository, never()).save(any());
    }

    @Test
    void deletePortfolio_byOwner_deletesPortfolioAndPhysicalFiles() {
        Portfolio portfolio = new Portfolio(owner, "Title", "Desc", "Design");
        ReflectionTestUtils.setField(portfolio, "id", 10L);

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(owner));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));

        portfolioService.deletePortfolio("alice@example.com", 10L);

        verify(portfolioRepository).delete(portfolio);
        verify(portfolioFileService).deletePhysicalFiles(List.of());
    }
}

