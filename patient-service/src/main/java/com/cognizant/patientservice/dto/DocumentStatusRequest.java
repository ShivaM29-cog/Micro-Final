package com.cognizant.patientservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DocumentStatusRequest {
    @NotBlank(message = "Document status is required")
    private String status;
}
