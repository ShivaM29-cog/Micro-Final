package com.cognizant.reportingservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReportRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Type is required (SUMMARY / COMPLIANCE / APPOINTMENT / HOSPITAL / TREATMENT)")
    private String type;
}
