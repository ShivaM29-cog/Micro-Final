package com.cognizant.treatmentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicalHistoryDTO {
    private String patientName;
    private List<TreatmentHistoryDTO> treatments;
}