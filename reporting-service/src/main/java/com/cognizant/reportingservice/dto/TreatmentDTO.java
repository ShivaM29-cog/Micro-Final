package com.cognizant.reportingservice.dto;

import lombok.Data;

@Data
public class TreatmentDTO {
    private Integer treatmentID;
    private Integer patientID;
    private Integer doctorID;
    private String patientName;
    private String doctorName;
    private String diagnosis;
    private String prescription;
    private String status;
    private String date;
}
