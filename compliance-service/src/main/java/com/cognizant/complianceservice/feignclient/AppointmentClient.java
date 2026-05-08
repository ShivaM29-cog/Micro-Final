package com.cognizant.complianceservice.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "APPOINTMENT-SERVICE")
public interface AppointmentClient {
    @GetMapping("/api/appointments/{id}")
    Object getAppointmentById(@PathVariable Integer id);
}
