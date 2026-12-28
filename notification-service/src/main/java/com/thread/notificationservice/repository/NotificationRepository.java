
package com.thread.notificationservice.repository;

import com.thread.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Get all notifications for a user
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);

    // Get unread notifications
    List<Notification> findByRecipientIdAndIsReadFalseOrderByCreatedAtDesc(
            Long recipientId);

    // Count unread notifications
    long countByRecipientIdAndIsReadFalse(Long recipientId);
}
