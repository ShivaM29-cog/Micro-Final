package com.cognizant.treatmentservice.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TreatmentRequest {
    @NotNull(message = "Patient ID is mandatory")
    private Integer patientId;

//    @NotNull(message = "Doctor ID is mandatory")
//    private Integer doctorId;

    @NotBlank(message = "Diagnosis is mandatory and cannot be blank")
    private String diagnosis;

    @NotBlank(message = "Prescription is mandatory and cannot be blank")
    private String prescription;


    @NotBlank(message = "Status is mandatory")
    @Pattern(regexp = "^(Active|Scheduled|Suspended|Completed)$",
            message = "Status must be one of: Active, Scheduled, Suspended, Completed")
    private String status;
}