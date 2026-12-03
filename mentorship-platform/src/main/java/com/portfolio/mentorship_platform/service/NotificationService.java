package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.NotificationPageResponse;
import com.portfolio.mentorship_platform.entity.Notification;
import com.portfolio.mentorship_platform.entity.NotificationType;
import com.portfolio.mentorship_platform.entity.User;

public interface NotificationService {

    /**
     * Programmatic helper used by other services to dispatch a notification.
     */
    Notification send(User recipient, NotificationType type,
                      String title, String message, Long referenceId);

    NotificationPageResponse getMyNotifications(String email, int page, int size, Boolean unreadOnly);

    Notification markAsRead(String email, Long notificationId);

    int markAllAsRead(String email);

    long countUnread(String email);
}
