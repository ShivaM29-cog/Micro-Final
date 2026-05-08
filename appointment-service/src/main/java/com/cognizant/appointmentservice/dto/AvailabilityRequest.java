package com.cognizant.appointmentservice.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class AvailabilityRequest {
    @NotNull(message = "Doctor ID is required")
    private Integer doctorid;

    @NotNull(message = "Date is required")
    @FutureOrPresent(message = "Date cannot be in the past")
    private LocalDate date;

    @NotEmpty(message = "At least one slot period is required")
    private List<Integer> slotPeriod;
}