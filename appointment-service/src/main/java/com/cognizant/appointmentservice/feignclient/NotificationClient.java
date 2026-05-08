package com.cognizant.appointmentservice.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name="NOTIFICATION-SERVICE")
public interface NotificationClient {

    @PostMapping("/api/notifications/create")
    void createNotification(@RequestParam Integer userId, @RequestParam Integer entityId, @RequestParam String message, @RequestParam String category);
}
