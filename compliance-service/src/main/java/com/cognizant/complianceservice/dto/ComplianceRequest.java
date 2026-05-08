package com.cognizant.complianceservice.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ComplianceRequest {

    @NotNull(message = "Entity ID is required")
    private Integer entityId;

    @NotBlank(message = "Type is required (Appointment / Treatment / Hospital)")
    private String type;

    @NotBlank(message = "Result is required (Pass / Fail / Pending)")
    private String result;

    private String notes;

    // NEW FIELD: The deadline date passed from Postman/Frontend
    @NotNull(message = "Deadline date is required")
    @FutureOrPresent(message = "Deadline date cannot be in the past")
    private LocalDate date;
}