package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.CreateReviewRequest;
import com.portfolio.mentorship_platform.dto.ReviewRequestResponse;
import com.portfolio.mentorship_platform.entity.*;
import com.portfolio.mentorship_platform.repository.MentorProfileRepository;
import com.portfolio.mentorship_platform.repository.PortfolioRepository;
import com.portfolio.mentorship_platform.repository.PortfolioReviewRequestRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioReviewServiceImplTest {

    @Mock
    private PortfolioReviewRequestRepository reviewRepository;
    @Mock
    private PortfolioRepository portfolioRepository;
    @Mock
    private MentorProfileRepository mentorRepository;
    @Mock
    private UserRepository userRepository;

    private PortfolioReviewServiceImpl reviewService;
    private User requester;
    private User mentorUser;
    private Portfolio portfolio;
    private MentorProfile mentor;

    @BeforeEach
    void setUp() {
        reviewService = new PortfolioReviewServiceImpl(
                reviewRepository, portfolioRepository, mentorRepository, userRepository);

        requester = new User("Requester", "requester@example.com", "hashed");
        ReflectionTestUtils.setField(requester, "id", 1L);
        mentorUser = new User("Mentor", "mentor@example.com", "hashed");
        mentorUser.setRole(Role.MENTOR);
        ReflectionTestUtils.setField(mentorUser, "id", 2L);

        portfolio = new Portfolio(requester, "Portfolio", "Description", "Design");
        ReflectionTestUtils.setField(portfolio, "id", 10L);
        mentor = new MentorProfile(mentorUser);
        mentor.setMentorshipAvailable(true);
        ReflectionTestUtils.setField(mentor, "id", 20L);
    }

    @Test
    void createRequest_requiresOwnedPortfolioAndAvailableMentor() {
        when(userRepository.findByEmail("requester@example.com")).thenReturn(Optional.of(requester));
        when(portfolioRepository.findById(10L)).thenReturn(Optional.of(portfolio));
        when(mentorRepository.findById(20L)).thenReturn(Optional.of(mentor));
        when(reviewRepository.existsByPortfolioIdAndMentorIdAndStatusIn(
                10L, 20L, List.of(ReviewStatus.PENDING, ReviewStatus.ACCEPTED))).thenReturn(false);
        when(reviewRepository.save(any(PortfolioReviewRequest.class))).thenAnswer(invocation -> {
            PortfolioReviewRequest request = invocation.getArgument(0);
            ReflectionTestUtils.setField(request, "id", 30L);
            return request;
        });

        ReviewRequestResponse response = reviewService.createRequest(
                "requester@example.com",
                new CreateReviewRequest(10L, 20L, "Please review my work"));

        assertEquals(30L, response.id());
        assertEquals("PENDING", response.status());
        assertEquals(10L, response.portfolioId());
    }

    @Test
    void mentorCanAcceptPendingRequest() {
        when(userRepository.findByEmail("mentor@example.com")).thenReturn(Optional.of(mentorUser));
        PortfolioReviewRequest request =
                new PortfolioReviewRequest(portfolio, requester, mentor, "Review");
        ReflectionTestUtils.setField(request, "id", 30L);
        when(reviewRepository.findById(30L)).thenReturn(Optional.of(request));
        when(reviewRepository.save(request)).thenReturn(request);

        ReviewRequestResponse response =
                reviewService.acceptRequest("mentor@example.com", 30L);

        assertEquals("ACCEPTED", response.status());
    }
}
