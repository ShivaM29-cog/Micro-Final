package com.cognizant.reportingservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cognizant.reportingservice.dao.ReportRepository;
import com.cognizant.reportingservice.dto.AppointmentDTO;
import com.cognizant.reportingservice.dto.ComplianceDTO;
import com.cognizant.reportingservice.dto.DashboardSummary;
import com.cognizant.reportingservice.dto.ReportRequest;
import com.cognizant.reportingservice.dto.UserDTO;
import com.cognizant.reportingservice.entity.Report;
import com.cognizant.reportingservice.exception.BadRequestException;
import com.cognizant.reportingservice.exception.ResourceNotFoundException;
import com.cognizant.reportingservice.feignclient.AppointmentClient;
import com.cognizant.reportingservice.feignclient.ComplianceClient;
import com.cognizant.reportingservice.feignclient.HospitalClient;
import com.cognizant.reportingservice.feignclient.TreatmentClient;
import com.cognizant.reportingservice.feignclient.UserClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;
    @Mock
    private AppointmentClient appointmentClient;
    @Mock
    private HospitalClient hospitalClient;
    @Mock
    private UserClient userClient;
    @Mock
    private ComplianceClient complianceClient;
    @Mock
    private TreatmentClient treatmentClient;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private ReportService reportService;

    @Test
    void dashboardCountsCheckedInAppointmentsAsCompleted() {
        AppointmentDTO appointment = new AppointmentDTO();
        appointment.setStatus("CHECKED_IN");
        UserDTO user = new UserDTO();
        user.setRole("PATIENT");
        when(appointmentClient.getAllAppointments()).thenReturn(List.of(appointment));
        when(userClient.getAllUsers(null)).thenReturn(List.of(user));

        assertThat(reportService.getDashboardSummary().getCompletedAppointments()).isEqualTo(1);
    }

    @Test
    void dashboardAggregatesComplianceAndAttentionMetrics() {
        AppointmentDTO pendingAppointment = new AppointmentDTO();
        pendingAppointment.setStatus("Pending");
        ComplianceDTO pass = new ComplianceDTO();
        pass.setEntityId("HOSPITAL-1");
        pass.setResult("Passed");
        ComplianceDTO failed = new ComplianceDTO();
        failed.setEntityId("APPT-9");
        failed.setResult("FAILED");
        ComplianceDTO open = new ComplianceDTO();
        open.setEntityId("TREATMENT-3");
        open.setResult("In Progress");

        when(appointmentClient.getAllAppointments()).thenReturn(List.of(pendingAppointment));
        when(complianceClient.getAllCompliance()).thenReturn(List.of(pass, failed, open));
        when(jdbcTemplate.queryForObject(ArgumentMatchers.anyString(), ArgumentMatchers.eq(Long.class)))
                .thenThrow(new IllegalStateException("No database in unit test"));

        DashboardSummary summary = reportService.getDashboardSummary();

        assertThat(summary.getPendingAppointments()).isEqualTo(1);
        assertThat(summary.getCompliancePass()).isEqualTo(1);
        assertThat(summary.getComplianceFail()).isEqualTo(1);
        assertThat(summary.getCompliancePending()).isEqualTo(1);
        assertThat(summary.getTotalComplianceChecks()).isEqualTo(3);
        assertThat(summary.getOpenComplianceChecks()).isEqualTo(1);
        assertThat(summary.getFailedCompliance()).isEqualTo(1);
        assertThat(summary.getAttentionNeeded()).isEqualTo(2);
    }

    @Test
    void generateReportRejectsInvalidType() {
        ReportRequest request = new ReportRequest();
        request.setTitle("Bad");
        request.setType("UNKNOWN");

        assertThatThrownBy(() -> reportService.generateReport(request, 1))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void deleteReportThrowsWhenMissing() {
        when(reportRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reportService.deleteReport(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void generateReportPersistsValidReport() throws Exception {
        ReportRequest request = new ReportRequest();
        request.setTitle("Summary");
        request.setType("SUMMARY");
        Report saved = new Report();
        saved.setReportId(1);
        saved.setTitle("Summary");
        saved.setType("SUMMARY");
        saved.setGeneratedBy(1);
        saved.setData("{}");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(reportRepository.save(any(Report.class))).thenReturn(saved);

        assertThat(reportService.generateReport(request, 1).getReportId()).isEqualTo(1);
        verify(reportRepository).save(any(Report.class));
    }

    @Test
    void generateComplianceReportSerializesAggregatedWorkload() throws Exception {
        ReportRequest request = new ReportRequest();
        request.setTitle("Compliance");
        request.setType("COMPLIANCE");
        Report saved = new Report();
        saved.setReportId(2);
        saved.setTitle("Compliance");
        saved.setType("COMPLIANCE");
        saved.setGeneratedBy(1);
        saved.setData("{}");
        AppointmentDTO pendingAppointment = new AppointmentDTO();
        pendingAppointment.setStatus("PENDING");
        ComplianceDTO failed = new ComplianceDTO();
        failed.setResult("FAILED");
        when(appointmentClient.getAllAppointments()).thenReturn(List.of(pendingAppointment));
        when(complianceClient.getAllCompliance()).thenReturn(List.of(failed));
        when(jdbcTemplate.queryForObject(ArgumentMatchers.anyString(), ArgumentMatchers.eq(Long.class)))
                .thenThrow(new IllegalStateException("No database in unit test"));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        when(reportRepository.save(any(Report.class))).thenReturn(saved);

        reportService.generateReport(request, 1);

        verify(objectMapper).writeValueAsString(org.mockito.ArgumentMatchers.argThat(data ->
                data instanceof com.cognizant.reportingservice.dto.ComplianceSummary summary
                        && summary.getTotalChecks() == 1
                        && summary.getFailedCompliance() == 1
                        && summary.getAttentionNeeded() == 2));
    }

    @Test
    void dashboardUsesDatabaseCountsForComplianceWorkloadAndAttentionNeeded() {
        when(jdbcTemplate.queryForObject(ArgumentMatchers.anyString(), ArgumentMatchers.eq(Long.class)))
                .thenReturn(7L, 2L, 3L, 2L, 5L);

        DashboardSummary summary = reportService.getDashboardSummary();

        assertThat(summary.getTotalComplianceChecks()).isEqualTo(7);
        assertThat(summary.getCompliancePass()).isEqualTo(2);
        assertThat(summary.getComplianceFail()).isEqualTo(3);
        assertThat(summary.getCompliancePending()).isEqualTo(2);
        assertThat(summary.getOpenComplianceChecks()).isEqualTo(2);
        assertThat(summary.getPendingAppointments()).isEqualTo(5);
        assertThat(summary.getFailedCompliance()).isEqualTo(3);
        assertThat(summary.getAttentionNeeded()).isEqualTo(8);
    }
}
