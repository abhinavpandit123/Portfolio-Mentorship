package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.CreateReviewRequest;
import com.portfolio.mentorship_platform.dto.ReviewRequestResponse;

import java.util.List;

public interface PortfolioReviewService {
    ReviewRequestResponse createRequest(String email, CreateReviewRequest request);
    List<ReviewRequestResponse> getMyRequests(String email);
    List<ReviewRequestResponse> getMentorRequests(String email);
    List<ReviewRequestResponse> getAssignedPortfolios(String email);
    ReviewRequestResponse cancelRequest(String email, Long requestId);
    ReviewRequestResponse acceptRequest(String email, Long requestId);
    ReviewRequestResponse rejectRequest(String email, Long requestId);
    ReviewRequestResponse completeRequest(String email, Long requestId);
}
