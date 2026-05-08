package com.cognizant.patientservice.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PatientResponse {
    private Integer patientID;
    private Integer userID;
    private String name;
    private LocalDate dob;
    private String gender;
    private String address;
    private String contactInfo;
    private String status;


    // ADD THIS FIELD TO FIX THE CONSTRUCTOR ERROR
    private String email;

}