package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.CreateReviewRequest;
import com.portfolio.mentorship_platform.dto.ReviewRequestResponse;
import com.portfolio.mentorship_platform.service.PortfolioReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class PortfolioReviewController {

    private final PortfolioReviewService reviewService;

    public PortfolioReviewController(PortfolioReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewRequestResponse createRequest(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody CreateReviewRequest request) {
        return reviewService.createRequest(user.getUsername(), request);
    }

    @GetMapping("/me")
    public List<ReviewRequestResponse> getMyRequests(
            @AuthenticationPrincipal UserDetails user) {
        return reviewService.getMyRequests(user.getUsername());
    }

    @GetMapping("/mentor")
    public List<ReviewRequestResponse> getMentorRequests(
            @AuthenticationPrincipal UserDetails user) {
        return reviewService.getMentorRequests(user.getUsername());
    }

    @GetMapping("/assigned")
    public List<ReviewRequestResponse> getAssignedPortfolios(
            @AuthenticationPrincipal UserDetails user) {
        return reviewService.getAssignedPortfolios(user.getUsername());
    }

    @PatchMapping("/{requestId}/cancel")
    public ReviewRequestResponse cancelRequest(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long requestId) {
        return reviewService.cancelRequest(user.getUsername(), requestId);
    }

    @PatchMapping("/{requestId}/accept")
    public ReviewRequestResponse acceptRequest(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long requestId) {
        return reviewService.acceptRequest(user.getUsername(), requestId);
    }

    @PatchMapping("/{requestId}/reject")
    public ReviewRequestResponse rejectRequest(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long requestId) {
        return reviewService.rejectRequest(user.getUsername(), requestId);
    }

    @PatchMapping("/{requestId}/complete")
    public ReviewRequestResponse completeRequest(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long requestId) {
        return reviewService.completeRequest(user.getUsername(), requestId);
    }
}
