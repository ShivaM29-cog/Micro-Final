package com.cognizant.notificationservice.controller;

import com.cognizant.notificationservice.dto.NotificationDTO;
import com.cognizant.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // Get notifications for a specific user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationDTO>> getNotificationsByUserId(@PathVariable Integer userId) {
        return ResponseEntity.ok(notificationService.getNotificationsByUserId(userId));
    }

    // Get unread notifications for a specific user
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotificationsByUserId(@PathVariable Integer userId) {
        return ResponseEntity.ok(notificationService.getUnreadNotificationsByUserId(userId));
    }

    // Mark notification as read
    @PutMapping("/{id}/read")
    public ResponseEntity<String> markAsRead(@PathVariable Integer id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok("Notification marked as read");
    }

    // Admin: Get all notifications
    @GetMapping("/all")
    public ResponseEntity<List<NotificationDTO>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }

    // Internal endpoint for other services to create notifications
    @PostMapping("/create")
    public ResponseEntity<NotificationDTO> createNotification(
            @RequestParam Integer userId,
            @RequestParam Integer entityId,
            @RequestParam String message,
            @RequestParam String category) {
        NotificationDTO notification = notificationService.createNotification(userId, entityId, message, category);
        return new ResponseEntity<>(notification, HttpStatus.CREATED);
    }
}
