package com.cognizant.notificationservice.service;

import com.cognizant.notificationservice.dao.NotificationRepository;
import com.cognizant.notificationservice.dto.NotificationDTO;
import com.cognizant.notificationservice.entity.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationDTO createNotification(Integer userId, Integer entityId, String message, String category) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setEntityId(entityId);
        notification.setMessage(message);
        notification.setCategory(category);
        notification.setStatus("SENT");
        notification.setCreatedDate(LocalDateTime.now());

        Notification saved = notificationRepository.save(notification);
        return mapToDTO(saved);
    }

    public List<NotificationDTO> getNotificationsByUserId(Integer userId) {
        return notificationRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<NotificationDTO> getUnreadNotificationsByUserId(Integer userId) {
        return notificationRepository.findByUserIdAndStatus(userId, "SENT")
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public void markAsRead(Integer notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setStatus("READ");
        notificationRepository.save(notification);
    }

    public List<NotificationDTO> getAllNotifications() {
        return notificationRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private NotificationDTO mapToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setNotificationId(notification.getNotificationId());
        dto.setUserId(notification.getUserId());
        dto.setEntityId(notification.getEntityId());
        dto.setMessage(notification.getMessage());
        dto.setCategory(notification.getCategory());
        dto.setStatus(notification.getStatus());
        dto.setCreatedDate(notification.getCreatedDate());
        return dto;
    }
}
