package com.cognizant.treatmentservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TreatmentResponse {
    @JsonProperty("treatmentId")
    private Integer treatmentID;

    @JsonProperty("patientId")
    private Integer patientID;

    @JsonProperty("doctorId")
    private Integer doctorID;

    // These require a Feign call to Patient/User service to fill
    private String patientName;
    private String doctorName;

    private String diagnosis;
    private String prescription;
    private String status;
    private LocalDate date;

}