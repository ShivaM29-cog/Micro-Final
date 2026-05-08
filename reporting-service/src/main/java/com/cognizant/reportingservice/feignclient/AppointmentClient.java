package com.cognizant.reportingservice.feignclient;

import com.cognizant.reportingservice.dto.AppointmentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "APPOINTMENT-SERVICE")
public interface AppointmentClient {

    @GetMapping("/api/appointments/all")
    List<AppointmentDTO> getAllAppointments();
}
