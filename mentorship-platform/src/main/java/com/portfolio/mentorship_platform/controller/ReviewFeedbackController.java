package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.ReviewFeedbackRequest;
import com.portfolio.mentorship_platform.dto.ReviewFeedbackResponse;
import com.portfolio.mentorship_platform.service.ReviewFeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/review-feedback")
public class ReviewFeedbackController {

    private final ReviewFeedbackService feedbackService;

    public ReviewFeedbackController(ReviewFeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }
                                                                                
    @PostMapping("/{reviewRequestId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewFeedbackResponse submitFeedback(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long reviewRequestId,
            @Valid @RequestBody ReviewFeedbackRequest request) {
        return feedbackService.submitFeedback(user.getUsername(), reviewRequestId, request);
    }

    @GetMapping("/{reviewRequestId}")
    public ReviewFeedbackResponse getFeedback(@PathVariable Long reviewRequestId) {
        return feedbackService.getFeedback(reviewRequestId);
    }

    @GetMapping("/history/me")
    public List<ReviewFeedbackResponse> getMyHistory(
            @AuthenticationPrincipal UserDetails user) {
        return feedbackService.getMyReviewHistory(user.getUsername());
    }

    @GetMapping("/history/mentor")
    public List<ReviewFeedbackResponse> getMentorHistory(
            @AuthenticationPrincipal UserDetails user) {
        return feedbackService.getMentorReviewHistory(user.getUsername());
    }
}
