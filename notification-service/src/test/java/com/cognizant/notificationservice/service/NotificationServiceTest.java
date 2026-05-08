package com.cognizant.notificationservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cognizant.notificationservice.dao.NotificationRepository;
import com.cognizant.notificationservice.dto.NotificationDTO;
import com.cognizant.notificationservice.entity.Notification;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void createNotificationPersistsSentNotification() {
        Notification saved = notification(1, 10, "SENT");
        when(notificationRepository.save(any(Notification.class))).thenReturn(saved);

        NotificationDTO dto = notificationService.createNotification(10, 20, "Hello", "COMPLIANCE");

        assertThat(dto.getStatus()).isEqualTo("SENT");
        assertThat(dto.getUserId()).isEqualTo(10);
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void getUnreadNotificationsReturnsOnlySentNotifications() {
        when(notificationRepository.findByUserIdAndStatus(10, "SENT")).thenReturn(List.of(notification(1, 10, "SENT")));

        assertThat(notificationService.getUnreadNotificationsByUserId(10)).hasSize(1);
    }

    @Test
    void markAsReadThrowsWhenNotificationDoesNotExist() {
        when(notificationRepository.findById(404)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.markAsRead(404))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Notification not found");
    }

    private Notification notification(Integer id, Integer userId, String status) {
        Notification notification = new Notification();
        notification.setNotificationId(id);
        notification.setUserId(userId);
        notification.setEntityId(20);
        notification.setMessage("Hello");
        notification.setCategory("COMPLIANCE");
        notification.setStatus(status);
        notification.setCreatedDate(LocalDateTime.now());
        return notification;
    }
}
