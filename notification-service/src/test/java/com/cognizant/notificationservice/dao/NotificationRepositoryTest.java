package com.cognizant.notificationservice.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.cognizant.notificationservice.entity.Notification;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void findByUserIdAndStatusReturnsMatchingNotifications() {
        Notification notification = new Notification();
        notification.setUserId(10);
        notification.setEntityId(20);
        notification.setMessage("Appointment confirmed");
        notification.setCategory("APPOINTMENT");
        notification.setStatus("UNREAD");
        notification.setCreatedDate(LocalDateTime.now());
        notificationRepository.save(notification);

        assertThat(notificationRepository.findByUserId(10)).hasSize(1);
        assertThat(notificationRepository.findByUserIdAndStatus(10, "UNREAD")).hasSize(1);
        assertThat(notificationRepository.findByUserIdAndStatus(10, "READ")).isEmpty();
        assertThat(notificationRepository.findByUserId(999)).isEmpty();
    }
}
