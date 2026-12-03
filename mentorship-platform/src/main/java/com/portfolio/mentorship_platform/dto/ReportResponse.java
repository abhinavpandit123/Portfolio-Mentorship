package com.portfolio.mentorship_platform.dto;

import com.portfolio.mentorship_platform.entity.Report;
import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        Long reporterId,
        String reporterName,
        Long reportedUserId,
        String reportedUserName,
        String subject,
        String description,
        String status,
        String adminNotes,
        Long resolvedById,
        String resolvedByName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ReportResponse from(Report r) {
        return new ReportResponse(
                r.getId(),
                r.getReporter().getId(),
                r.getReporter().getName(),
                r.getReportedUser() != null ? r.getReportedUser().getId() : null,
                r.getReportedUser() != null ? r.getReportedUser().getName() : null,
                r.getSubject(),
                r.getDescription(),
                r.getStatus().name(),
                r.getAdminNotes(),
                r.getResolvedBy() != null ? r.getResolvedBy().getId() : null,
                r.getResolvedBy() != null ? r.getResolvedBy().getName() : null,
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }
}
