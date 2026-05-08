package com.cognizant.treatmentservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientUpdateRequest {
//    @NotNull(message = "Patient ID is mandatory")
//    private Integer patientId;
//    @NotNull(message = "Doctor ID is mandatory")
//    private Integer doctorId;
    private String diagnosis;
    private String prescription;
    @NotBlank(message = "Status is mandatory")
    @Pattern(regexp = "^(Active|Scheduled|Suspended|Completed)$",
            message = "Status must be one of: Active, Scheduled, Suspended, Completed")
    private String status;
}
