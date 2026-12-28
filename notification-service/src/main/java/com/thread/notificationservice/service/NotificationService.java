
package com.thread.notificationservice.service;

import com.thread.notificationservice.entity.Notification;
import com.thread.notificationservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Create notification
    public Notification createNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    // Get all notifications
    public List<Notification> getNotifications(Long recipientId) {
        return notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(recipientId);
    }

    // Get unread notifications
    public List<Notification> getUnreadNotifications(Long recipientId) {
        return notificationRepository
                .findByRecipientIdAndIsReadFalseOrderByCreatedAtDesc(recipientId);
    }

    // Get unread count
    public long getUnreadCount(Long recipientId) {
        return notificationRepository
                .countByRecipientIdAndIsReadFalse(recipientId);
    }

    // Mark notification as read
    public Notification markAsRead(Long id, Long recipientId) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        if (!notification.getRecipientId().equals(recipientId)) {
            throw new RuntimeException("Notification does not belong to this user");
        }

        notification.setRead(true);

        return notificationRepository.save(notification);
    }

    // Mark all notifications as read
    public void markAllAsRead(Long recipientId) {

        List<Notification> notifications = getUnreadNotifications(recipientId);

        for (Notification notification : notifications) {
            notification.setRead(true);
        }

        notificationRepository.saveAll(notifications);
    }

    // Delete notification
    public void deleteNotification(Long id, Long recipientId) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        if (!notification.getRecipientId().equals(recipientId)) {
            throw new RuntimeException("Notification does not belong to this user");
        }

        notificationRepository.delete(notification);
    }
}
