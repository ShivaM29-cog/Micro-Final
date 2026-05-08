package com.cognizant.treatmentservice.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientDTO {
    private Integer patientID;
    private Integer userID;     // Add this (sent by Patient Service)
    private String name;
    private LocalDate dob;
    private String gender;      // Add this (sent by Patient Service)
    private String address;     // Add this (sent by Patient Service)
    private String contactInfo; // Add this (sent by Patient Service)
    private String status;
    private String email;       // The most important field for security
}