package com.cognizant.reportingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummary {
    private long totalPatients;
    private long totalDoctors;
    private long totalAppointments;
    private long pendingAppointments;
    private long completedAppointments;
    private long cancelledAppointments;
    private long totalTreatments;
    private long totalHospitals;
    private long totalBeds;
    private long compliancePass;
    private long complianceFail;
    private long compliancePending;
    private long totalComplianceChecks;
    private long openComplianceChecks;
    private long attentionNeeded;
    private long failedCompliance;
}
