package com.cognizant.treatmentservice.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MedicalRecordResponseDTO {
    private Integer recordID;
    private LocalDate date;
    private String detailsJSON;
    private String status;

    // This holds the data fetched via API call to Patient Service
    private Object patientDetails;
    private Object userDetails;
}