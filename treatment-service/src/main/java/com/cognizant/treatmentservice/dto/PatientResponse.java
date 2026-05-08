package com.cognizant.treatmentservice.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponse {
    private Integer patientID;
    private Integer userID; // The underlying User ID for this patient
    private String name;
    private String gender;
    private String address;
    private String contactInfo;
    private String status;
    private LocalDate dob;

    public void setPatientId(int i) {
    }

    public void setMessage(String updated) {
    }
}