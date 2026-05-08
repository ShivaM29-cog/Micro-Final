package com.cognizant.treatmentservice.dto;

import lombok.Data;

@Data
public class MedicalSummaryDTO {
    private Integer patientId;
    private String summaryDetails;

    public MedicalSummaryDTO(Integer patientId, String s) {
    }

    public MedicalSummaryDTO() {

    }
    // Add any other fields that exist in the Patient Service version
}