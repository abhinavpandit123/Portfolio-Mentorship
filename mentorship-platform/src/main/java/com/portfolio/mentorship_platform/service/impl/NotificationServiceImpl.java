package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.NotificationPageResponse;
import com.portfolio.mentorship_platform.dto.NotificationResponse;
import com.portfolio.mentorship_platform.entity.Notification;
import com.portfolio.mentorship_platform.entity.NotificationType;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.repository.NotificationRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Notification send(User recipient, NotificationType type,
                             String title, String message, Long referenceId) {
        Notification notification = new Notification(recipient, type, title, message, referenceId);
        return notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationPageResponse getMyNotifications(String email, int page, int size, Boolean unreadOnly) {
        User user = findUser(email);
        Pageable pageable = PageRequest.of(page, size);

        Page<Notification> notifPage;
        if (Boolean.TRUE.equals(unreadOnly)) {
            notifPage = notificationRepository
                    .findAllByRecipientIdAndIsReadOrderByCreatedAtDesc(user.getId(), false, pageable);
        } else {
            notifPage = notificationRepository
                    .findAllByRecipientIdOrderByCreatedAtDesc(user.getId(), pageable);
        }

        List<NotificationResponse> content = notifPage.getContent()
                .stream()
                .map(NotificationResponse::from)
                .toList();

        long unreadCount = notificationRepository.countByRecipientIdAndIsRead(user.getId(), false);

        return new NotificationPageResponse(
                content,
                notifPage.getTotalElements(),
                notifPage.getTotalPages(),
                notifPage.getNumber(),
                unreadCount
        );
    }

    @Override
    @Transactional
    public Notification markAsRead(String email, Long notificationId) {
        User user = findUser(email);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found"));

        if (!notification.getRecipient().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Cannot access this notification");
        }

        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public int markAllAsRead(String email) {
        User user = findUser(email);
        return notificationRepository.markAllReadByRecipientId(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(String email) {
        User user = findUser(email);
        return notificationRepository.countByRecipientIdAndIsRead(user.getId(), false);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }
}
