package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.CreateReviewRequest;
import com.portfolio.mentorship_platform.dto.ReviewRequestResponse;
import com.portfolio.mentorship_platform.entity.*;
import com.portfolio.mentorship_platform.repository.MentorProfileRepository;
import com.portfolio.mentorship_platform.repository.PortfolioRepository;
import com.portfolio.mentorship_platform.repository.PortfolioReviewRequestRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.service.NotificationService;
import com.portfolio.mentorship_platform.service.PortfolioReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PortfolioReviewServiceImpl implements PortfolioReviewService {

    private final PortfolioReviewRequestRepository reviewRequestRepository;
    private final PortfolioRepository portfolioRepository;
    private final MentorProfileRepository mentorProfileRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public PortfolioReviewServiceImpl(
            PortfolioReviewRequestRepository reviewRequestRepository,
            PortfolioRepository portfolioRepository,
            MentorProfileRepository mentorProfileRepository,
            UserRepository userRepository) {
        this(reviewRequestRepository, portfolioRepository, mentorProfileRepository,
                userRepository, null);
    }

    @Autowired
    public PortfolioReviewServiceImpl(
            PortfolioReviewRequestRepository reviewRequestRepository,
            PortfolioRepository portfolioRepository,
            MentorProfileRepository mentorProfileRepository,
            UserRepository userRepository,
            NotificationService notificationService) {
        this.reviewRequestRepository = reviewRequestRepository;
        this.portfolioRepository = portfolioRepository;
        this.mentorProfileRepository = mentorProfileRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private PortfolioReviewRequest findRequest(Long requestId) {
        return reviewRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review request not found"));
    }

    private void requireMentor(User user, PortfolioReviewRequest request) {
        if (request.getMentor().getUser().getId().equals(user.getId())) {
            return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Only the assigned mentor can manage this request");
    }

    @Override
    @Transactional
    public ReviewRequestResponse createRequest(String email, CreateReviewRequest request) {
        User requester = findUser(email);
        Portfolio portfolio = portfolioRepository.findById(request.portfolioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Portfolio not found"));
        if (!portfolio.getUser().getId().equals(requester.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only request reviews for your own portfolio");
        }

        MentorProfile mentor = mentorProfileRepository.findById(request.mentorProfileId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mentor not found"));
        if (mentor.getUser().getRole() != Role.MENTOR
                || Boolean.FALSE.equals(mentor.getMentorshipAvailable())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "This mentor is not available for mentorship");
        }

        if (reviewRequestRepository.existsByPortfolioIdAndMentorIdAndStatusIn(
                portfolio.getId(), mentor.getId(),
                List.of(ReviewStatus.PENDING, ReviewStatus.ACCEPTED))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An active review request already exists");
        }

        PortfolioReviewRequest reviewRequest =
                new PortfolioReviewRequest(portfolio, requester, mentor, request.description());
        PortfolioReviewRequest saved = reviewRequestRepository.save(reviewRequest);
        if (notificationService != null) {
            notificationService.send(
                    mentor.getUser(),
                    NotificationType.REVIEW_REQUEST_RECEIVED,
                    "New portfolio review request",
                    requester.getName() + " requested a review for \"" + portfolio.getTitle() + "\".",
                    saved.getId());
        }
        return ReviewRequestResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewRequestResponse> getMyRequests(String email) {
        User requester = findUser(email);
        return reviewRequestRepository.findAllByRequesterIdOrderByUpdatedAtDesc(requester.getId())
                .stream().map(ReviewRequestResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewRequestResponse> getMentorRequests(String email) {
        User user = findUser(email);
        MentorProfile mentor = mentorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mentor profile not found"));
        return reviewRequestRepository.findAllByMentorIdOrderByUpdatedAtDesc(mentor.getId())
                .stream().map(ReviewRequestResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewRequestResponse> getAssignedPortfolios(String email) {
        User user = findUser(email);
        MentorProfile mentor = mentorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mentor profile not found"));
        return reviewRequestRepository.findAllByMentorIdAndStatusOrderByUpdatedAtDesc(
                        mentor.getId(), ReviewStatus.ACCEPTED)
                .stream().map(ReviewRequestResponse::from).toList();
    }

    @Override
    @Transactional
    public ReviewRequestResponse cancelRequest(String email, Long requestId) {
        User requester = findUser(email);
        PortfolioReviewRequest request = findRequest(requestId);
        if (!request.getRequester().getId().equals(requester.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the requester can cancel this request");
        }
        if (request.getStatus() != ReviewStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only pending requests can be cancelled");
        }
        request.setStatus(ReviewStatus.CANCELLED);
        return ReviewRequestResponse.from(reviewRequestRepository.save(request));
    }

    @Override
    @Transactional
    public ReviewRequestResponse acceptRequest(String email, Long requestId) {
        User mentor = findUser(email);
        PortfolioReviewRequest request = findRequest(requestId);
        requireMentor(mentor, request);
        if (request.getStatus() != ReviewStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only pending requests can be accepted");
        }
        request.setStatus(ReviewStatus.ACCEPTED);
        PortfolioReviewRequest saved = reviewRequestRepository.save(request);
        if (notificationService != null) {
            notificationService.send(
                    request.getRequester(),
                    NotificationType.REVIEW_REQUEST_ACCEPTED,
                    "Review request accepted",
                    "Your review request for \"" + request.getPortfolio().getTitle() + "\" was accepted.",
                    request.getId());
        }
        return ReviewRequestResponse.from(saved);
    }

    @Override
    @Transactional
    public ReviewRequestResponse rejectRequest(String email, Long requestId) {
        User mentor = findUser(email);
        PortfolioReviewRequest request = findRequest(requestId);
        requireMentor(mentor, request);
        if (request.getStatus() != ReviewStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only pending requests can be rejected");
        }
        request.setStatus(ReviewStatus.REJECTED);
        PortfolioReviewRequest saved = reviewRequestRepository.save(request);
        if (notificationService != null) {
            notificationService.send(
                    request.getRequester(),
                    NotificationType.REVIEW_REQUEST_REJECTED,
                    "Review request rejected",
                    "Your review request for \"" + request.getPortfolio().getTitle() + "\" was rejected.",
                    request.getId());
        }
        return ReviewRequestResponse.from(saved);
    }

    @Override
    @Transactional
    public ReviewRequestResponse completeRequest(String email, Long requestId) {
        User mentor = findUser(email);
        PortfolioReviewRequest request = findRequest(requestId);
        requireMentor(mentor, request);
        if (request.getStatus() != ReviewStatus.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only accepted requests can be completed");
        }
        request.setStatus(ReviewStatus.COMPLETED);
        return ReviewRequestResponse.from(reviewRequestRepository.save(request));
    }
}
