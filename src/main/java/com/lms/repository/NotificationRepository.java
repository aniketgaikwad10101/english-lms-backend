
package com.lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import com.lms.entity.Notification;
import com.lms.entity.User;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Get all notifications for a particular user
    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);

    // Count unread notifications for a user
    long countByRecipientAndReadFalse(User recipient);

    // Get unread notifications for a user
    List<Notification> findByRecipientAndReadFalseOrderByCreatedAtDesc(
            User recipient);
    
    Optional<Notification> findByIdAndRecipient_Id(
            Long id, Long recipientId);
    
    Page<Notification> findByRecipientOrderByCreatedAtDesc(
            User recipient,
            Pageable pageable);
}
