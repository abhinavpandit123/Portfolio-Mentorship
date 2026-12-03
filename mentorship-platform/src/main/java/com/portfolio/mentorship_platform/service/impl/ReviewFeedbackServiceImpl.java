package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.ReviewFeedbackRequest;
import com.portfolio.mentorship_platform.dto.ReviewFeedbackResponse;
import com.portfolio.mentorship_platform.entity.*;
import com.portfolio.mentorship_platform.repository.MentorProfileRepository;
import com.portfolio.mentorship_platform.repository.PortfolioReviewRequestRepository;
import com.portfolio.mentorship_platform.repository.ReviewFeedbackRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.service.NotificationService;
import com.portfolio.mentorship_platform.service.ReviewFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReviewFeedbackServiceImpl implements ReviewFeedbackService {

    private final ReviewFeedbackRepository feedbackRepository;
    private final PortfolioReviewRequestRepository reviewRequestRepository;
    private final MentorProfileRepository mentorProfileRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReviewFeedbackServiceImpl(
            ReviewFeedbackRepository feedbackRepository,
            PortfolioReviewRequestRepository reviewRequestRepository,
            MentorProfileRepository mentorProfileRepository,
            UserRepository userRepository) {
        this(feedbackRepository, reviewRequestRepository, mentorProfileRepository,
                userRepository, null);
    }

    @Autowired
    public ReviewFeedbackServiceImpl(
            ReviewFeedbackRepository feedbackRepository,
            PortfolioReviewRequestRepository reviewRequestRepository,
            MentorProfileRepository mentorProfileRepository,
            UserRepository userRepository,
            NotificationService notificationService) {
        this.feedbackRepository = feedbackRepository;
        this.reviewRequestRepository = reviewRequestRepository;
        this.mentorProfileRepository = mentorProfileRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Override
    @Transactional
    public ReviewFeedbackResponse submitFeedback(String email, Long reviewRequestId,
                                                 ReviewFeedbackRequest request) {
        User mentorUser = findUser(email);
        MentorProfile mentor = mentorProfileRepository.findByUserId(mentorUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mentor profile not found"));

        PortfolioReviewRequest review = reviewRequestRepository.findById(reviewRequestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review request not found"));
        if (!review.getMentor().getId().equals(mentor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned mentor can submit feedback");
        }
        if (review.getStatus() != ReviewStatus.COMPLETED
                && review.getStatus() != ReviewStatus.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Feedback can only be submitted for accepted or completed reviews");
        }
        if (feedbackRepository.findByReviewRequestId(reviewRequestId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Feedback has already been submitted for this review");
        }

        ReviewFeedback feedback = new ReviewFeedback(
                review, mentor, request.rating(), request.writtenFeedback(),
                request.categoryRatings(), request.strengths(),
                request.weaknesses(), request.improvementSuggestions());
        ReviewFeedback saved = feedbackRepository.save(feedback);
        if (notificationService != null) {
            notificationService.send(
                    review.getRequester(),
                    NotificationType.FEEDBACK_RECEIVED,
                    "Feedback received",
                    "Your mentor submitted feedback for \"" +
                            review.getPortfolio().getTitle() + "\".",
                    review.getId());
        }
        return ReviewFeedbackResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewFeedbackResponse getFeedback(Long reviewRequestId) {
        return feedbackRepository.findByReviewRequestId(reviewRequestId)
                .map(ReviewFeedbackResponse::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Feedback not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewFeedbackResponse> getMyReviewHistory(String email) {
        User requester = findUser(email);
        return feedbackRepository.findAllByReviewRequestRequesterIdOrderByUpdatedAtDesc(
                        requester.getId())
                .stream().map(ReviewFeedbackResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewFeedbackResponse> getMentorReviewHistory(String email) {
        User user = findUser(email);
        MentorProfile mentor = mentorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mentor profile not found"));
        return feedbackRepository.findAllByMentorIdOrderByUpdatedAtDesc(mentor.getId())
                .stream().map(ReviewFeedbackResponse::from).toList();
    }
}
