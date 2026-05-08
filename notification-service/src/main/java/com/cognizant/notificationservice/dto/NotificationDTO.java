package com.cognizant.notificationservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {

    private Integer notificationId;
    private Integer userId;
    private Integer entityId;
    private String message;
    private String category;
    private String status;
    private LocalDateTime createdDate;
}
