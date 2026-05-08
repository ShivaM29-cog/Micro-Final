package com.cognizant.treatmentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TreatmentHistoryDTO {
    private Integer treatmentId;
    private String doctorName;
    private String diagnosis;
    private String prescription;
    private String status;
    private LocalDate date;


}