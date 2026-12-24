
package com.lms.controller;

import com.lms.dto.NotificationResponse;
import com.lms.service.NotificationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // GET MY NOTIFICATIONS
    @GetMapping("/my-notifications")
    public Page<NotificationResponse> getMyNotifications(
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable) {

        return notificationService.getMyNotifications(
                userDetails.getUsername(),
                pageable);
    }

    // GET UNREAD COUNT
    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount(
            Authentication authentication) {

        long count = notificationService.getUnreadCount(
                authentication.getName());

        return Map.of("unreadCount", count);
    }

    // MARK AS READ
    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication) {

        return notificationService.markAsRead(
                notificationId,
                authentication.getName());
    }
    
    @PatchMapping("/read-all")
    public ResponseEntity<String> markAllAsRead(
            @AuthenticationPrincipal UserDetails userDetails) {

        notificationService.markAllAsRead(userDetails.getUsername());

        return ResponseEntity.ok(
                "All notifications marked as read");
    }
}
