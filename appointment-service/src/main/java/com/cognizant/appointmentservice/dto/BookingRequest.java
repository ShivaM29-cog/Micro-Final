package com.cognizant.appointmentservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalTime;

@Data
public class BookingRequest {
    @NotNull(message = "Patient ID is required")
    private Integer patientid;

    @NotNull(message = "Schedule ID is required")
    private Integer scheduleid;

    @NotNull(message = "Requested time is required")
    private LocalTime requestedTime;
}