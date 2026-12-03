package com.portfolio.mentorship_platform.dto;

public record NotificationPageResponse(
                java.util.List<NotificationResponse> notifications,
                long totalElements,
                int totalPages,
                int currentPage,
                long unreadCount) {
}
