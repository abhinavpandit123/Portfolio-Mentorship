package com.portfolio.mentorship_platform.dto;

import java.util.Map;

public record PlatformStatsResponse(
        long totalUsers,
        long totalMentors,
        long totalAdmins,
        long totalPortfolios,
        long totalReviewRequests,
        long pendingReviewRequests,
        long totalFeedbacks,
        long openReports,
        Map<String, Long> reviewRequestsByStatus
) {
}
