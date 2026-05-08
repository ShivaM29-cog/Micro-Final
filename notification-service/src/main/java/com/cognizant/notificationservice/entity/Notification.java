package com.cognizant.notificationservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Integer notificationId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "entity_id", nullable = false)
    private Integer entityId;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @Column(name = "category", nullable = false)
    private String category; // Appointment, Treatment, Hospital, Compliance

    @Column(name = "status", nullable = false)
    private String status; // e.g., SENT, READ

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;
}
