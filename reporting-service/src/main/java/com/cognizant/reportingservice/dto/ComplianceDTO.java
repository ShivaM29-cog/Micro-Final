package com.cognizant.reportingservice.dto;

import lombok.Data;

@Data
public class ComplianceDTO {
    private Integer complianceID;
    private String entityId;
    private String type;
    private String result;
    private String date;
    private String notes;
}
