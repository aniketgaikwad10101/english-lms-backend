
package com.lms.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.lms.dto.NotificationResponse;
import com.lms.entity.Notification;
import com.lms.entity.User;
import com.lms.repository.NotificationRepository;
import com.lms.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // Create a notification for a particular user
    public NotificationResponse createNotification(
            String recipientEmail,
            String title,
            String message,
            String type) {

        User recipient = userRepository
                .findByEmail(recipientEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Notification notification = new Notification();

        notification.setRecipient(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);

        Notification saved =
                notificationRepository.save(notification);

        return convertToResponse(saved);
    }

    // Get all notifications belonging to the logged-in user
    public Page<NotificationResponse> getMyNotifications(
            String email,
            Pageable pageable) {

        User user = getUserByEmail(email);

        return notificationRepository
                .findByRecipientOrderByCreatedAtDesc(user, pageable)
                .map(this::convertToResponse);
    }

    // Count unread notifications
    public long getUnreadCount(String email) {

        User user = getUserByEmail(email);

        return notificationRepository
                .countByRecipientAndReadFalse(user);
    }

    // Mark a notification as read
    @Transactional
    public NotificationResponse markAsRead(
            Long notificationId,
            String email) {

        User user = getUserByEmail(email);

        Notification notification = notificationRepository
                .findByIdAndRecipient_Id(
                        notificationId, user.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Notification not found"));

        notification.setRead(true);

        Notification saved =
                notificationRepository.save(notification);

        return convertToResponse(saved);
    }

    // Find user using existing UserRepository
    private User getUserByEmail(String email) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }
    public void markAllAsRead(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<Notification> notifications =
                notificationRepository
                        .findByRecipientAndReadFalseOrderByCreatedAtDesc(user);

        for (Notification notification : notifications) {
            notification.setRead(true);
        }

        notificationRepository.saveAll(notifications);
    }

    // Convert entity to DTO
    private NotificationResponse convertToResponse(
            Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
