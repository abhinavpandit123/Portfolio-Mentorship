package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.NotificationPageResponse;
import com.portfolio.mentorship_platform.dto.NotificationResponse;
import com.portfolio.mentorship_platform.entity.Notification;
import com.portfolio.mentorship_platform.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * GET /api/notifications?page=0&size=20&unreadOnly=false
     */
    @GetMapping
    public NotificationPageResponse getMyNotifications(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Boolean unreadOnly) {
        return notificationService.getMyNotifications(user.getUsername(), page, size, unreadOnly);
    }

    /**
     * PATCH /api/notifications/{id}/read
     */
    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long notificationId) {
        Notification n = notificationService.markAsRead(user.getUsername(), notificationId);
        return NotificationResponse.from(n);
    }

    /**
     * PATCH /api/notifications/read-all
     */
    @PatchMapping("/read-all")
    public ResponseEntity<Map<String, Object>> markAllAsRead(
            @AuthenticationPrincipal UserDetails user) {
        int count = notificationService.markAllAsRead(user.getUsername());
        return ResponseEntity.ok(Map.of("markedRead", count));
    }

    /**
     * GET /api/notifications/unread-count
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(
            @AuthenticationPrincipal UserDetails user) {
        long count = notificationService.countUnread(user.getUsername());
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }
}
