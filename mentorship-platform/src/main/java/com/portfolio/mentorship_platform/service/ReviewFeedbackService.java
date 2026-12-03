package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.ReviewFeedbackRequest;
import com.portfolio.mentorship_platform.dto.ReviewFeedbackResponse;

import java.util.List;

public interface ReviewFeedbackService {
    ReviewFeedbackResponse submitFeedback(String email, Long reviewRequestId,
                                          ReviewFeedbackRequest request);
    ReviewFeedbackResponse getFeedback(Long reviewRequestId);
    List<ReviewFeedbackResponse> getMyReviewHistory(String email);
    List<ReviewFeedbackResponse> getMentorReviewHistory(String email);
}
