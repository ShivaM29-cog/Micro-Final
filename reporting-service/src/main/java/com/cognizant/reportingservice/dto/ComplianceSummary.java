package com.cognizant.reportingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceSummary {
    private long totalChecks;
    private long openChecks;
    private long passedChecks;
    private long failedChecks;
    private long pendingChecks;
    private long failedCompliance;
    private long pendingAppointments;
    private long attentionNeeded;
}
