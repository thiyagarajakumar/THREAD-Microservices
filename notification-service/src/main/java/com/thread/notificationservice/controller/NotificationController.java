
package com.thread.notificationservice.controller;

import com.thread.notificationservice.entity.Notification;
import com.thread.notificationservice.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Create notification
    @PostMapping
    public Notification createNotification(
            @RequestBody Notification notification) {
        return notificationService.createNotification(notification);
    }

    // Get all notifications
    @GetMapping
    public List<Notification> getNotifications(
            @RequestParam Long recipientId) {
        return notificationService.getNotifications(recipientId);
    }

    // Get unread notifications
    @GetMapping("/unread")
    public List<Notification> getUnreadNotifications(
            @RequestParam Long recipientId) {
        return notificationService.getUnreadNotifications(recipientId);
    }

    // Get unread count
    @GetMapping("/unread-count")
    public long getUnreadCount(
            @RequestParam Long recipientId) {
        return notificationService.getUnreadCount(recipientId);
    }

    // Mark one notification as read
    @PutMapping("/{id}/read")
    public Notification markAsRead(
            @PathVariable Long id,
            @RequestParam Long recipientId) {
        return notificationService.markAsRead(id, recipientId);
    }

    // Mark all notifications as read
    @PutMapping("/read-all")
    public String markAllAsRead(
            @RequestParam Long recipientId) {
        notificationService.markAllAsRead(recipientId);
        return "All notifications marked as read";
    }

    // Delete notification
    @DeleteMapping("/{id}")
    public String deleteNotification(
            @PathVariable Long id,
            @RequestParam Long recipientId) {
        notificationService.deleteNotification(id, recipientId);
        return "Notification deleted successfully";
    }
}
