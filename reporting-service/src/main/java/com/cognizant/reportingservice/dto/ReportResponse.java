package com.cognizant.reportingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {
    private Integer reportId;
    private String title;
    private String type;
    private Integer generatedBy;
    private LocalDateTime generatedAt;
    private String data;
}
