package com.cognizant.reportingservice.service;

import com.cognizant.reportingservice.dao.ReportRepository;
import com.cognizant.reportingservice.dto.*;
import com.cognizant.reportingservice.entity.Report;
import com.cognizant.reportingservice.exception.BadRequestException;
import com.cognizant.reportingservice.exception.ResourceNotFoundException;
import com.cognizant.reportingservice.feignclient.AppointmentClient;
import com.cognizant.reportingservice.feignclient.ComplianceClient;
import com.cognizant.reportingservice.feignclient.HospitalClient;
import com.cognizant.reportingservice.feignclient.TreatmentClient;
import com.cognizant.reportingservice.feignclient.UserClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final Set<String> VALID_TYPES = Set.of("SUMMARY", "COMPLIANCE", "APPOINTMENT", "HOSPITAL", "TREATMENT");

    private final ReportRepository reportRepository;
    private final AppointmentClient appointmentClient;
    private final HospitalClient hospitalClient;
    private final UserClient userClient;
    private final ComplianceClient complianceClient;
    private final TreatmentClient treatmentClient;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate jdbcTemplate;

    // -----------------------------------------------------------------------
    // Live aggregated dashboard summary (does NOT persist anything)
    // -----------------------------------------------------------------------
    @Transactional(readOnly = true)
    public DashboardSummary getDashboardSummary() {
        log.info("Building live dashboard summary");

        // Fetch data from each service, wrapping in try-catch for resilience
        List<AppointmentDTO> appointments = fetchAppointments();
        List<HospitalDTO> hospitals = fetchHospitals();
        List<UserDTO> users = fetchUsers();
        List<ComplianceDTO> complianceRecords = fetchCompliance();
        List<TreatmentDTO> treatments = fetchTreatments();

        // Count users by role
        long totalPatients = users.stream().filter(u -> "PATIENT".equalsIgnoreCase(u.getRole())).count();
        long totalDoctors = users.stream().filter(u -> "DOCTOR".equalsIgnoreCase(u.getRole())).count();

        // Count appointments by status
        long totalAppointments = appointments.size();
        long pendingAppointments = appointments.stream().filter(a -> hasStatus(a.getStatus(), "PENDING")).count();
        long completedAppointments = appointments.stream()
                .filter(a -> hasStatus(a.getStatus(), "COMPLETED", "CHECKED_IN", "CHECKED-IN", "CHECKED IN"))
                .count();
        long cancelledAppointments = appointments.stream().filter(a -> hasStatus(a.getStatus(), "CANCELLED", "CANCELED")).count();

        // Hospital stats
        long totalHospitals = hospitals.size();
        long totalBeds = hospitals.stream()
                .filter(h -> h.getCapacity() != null)
                .mapToLong(HospitalDTO::getCapacity)
                .sum();

        ComplianceSummary complianceSummary = fetchComplianceSummaryFromDatabase();
        if (complianceSummary == null) {
            complianceSummary = summarizeCompliance(complianceRecords, pendingAppointments);
        } else {
            pendingAppointments = complianceSummary.getPendingAppointments();
        }

        return DashboardSummary.builder()
                .totalPatients(totalPatients)
                .totalDoctors(totalDoctors)
                .totalAppointments(totalAppointments)
                .pendingAppointments(pendingAppointments)
                .completedAppointments(completedAppointments)
                .cancelledAppointments(cancelledAppointments)
                .totalTreatments(treatments.size())
                .totalHospitals(totalHospitals)
                .totalBeds(totalBeds)
                .compliancePass(complianceSummary.getPassedChecks())
                .complianceFail(complianceSummary.getFailedChecks())
                .compliancePending(complianceSummary.getPendingChecks())
                .totalComplianceChecks(complianceSummary.getTotalChecks())
                .openComplianceChecks(complianceSummary.getOpenChecks())
                .failedCompliance(complianceSummary.getFailedCompliance())
                .attentionNeeded(complianceSummary.getAttentionNeeded())
                .build();
    }

    private ComplianceSummary getComplianceSummary() {
        ComplianceSummary complianceSummary = fetchComplianceSummaryFromDatabase();
        if (complianceSummary != null) {
            return complianceSummary;
        }

        List<AppointmentDTO> appointments = fetchAppointments();
        long pendingAppointments = appointments.stream().filter(a -> hasStatus(a.getStatus(), "PENDING")).count();
        return summarizeCompliance(fetchCompliance(), pendingAppointments);
    }

    private ComplianceSummary fetchComplianceSummaryFromDatabase() {
        try {
            long totalChecks = queryCount("""
                    SELECT COUNT(*)
                    FROM healthcare_compliance_db.compliance_record
                    """);
            long passedChecks = queryCount("""
                    SELECT COUNT(*)
                    FROM healthcare_compliance_db.compliance_record
                    WHERE UPPER(REPLACE(REPLACE(TRIM(COALESCE(result, '')), '-', '_'), ' ', '_')) IN ('PASS', 'PASSED')
                    """);
            long failedChecks = queryCount("""
                    SELECT COUNT(*)
                    FROM healthcare_compliance_db.compliance_record
                    WHERE UPPER(REPLACE(REPLACE(TRIM(COALESCE(result, '')), '-', '_'), ' ', '_')) IN ('FAIL', 'FAILED')
                    """);
            long pendingChecks = queryCount("""
                    SELECT COUNT(*)
                    FROM healthcare_compliance_db.compliance_record
                    WHERE UPPER(REPLACE(REPLACE(TRIM(COALESCE(result, '')), '-', '_'), ' ', '_'))
                        IN ('PENDING', 'OPEN', 'IN_PROGRESS')
                    """);
            long pendingAppointments = queryCount("""
                    SELECT COUNT(*)
                    FROM healthcare_appointment_db.appointment
                    WHERE UPPER(REPLACE(REPLACE(TRIM(COALESCE(status, '')), '-', '_'), ' ', '_')) = 'PENDING'
                    """);

            return ComplianceSummary.builder()
                    .totalChecks(totalChecks)
                    .openChecks(pendingChecks)
                    .passedChecks(passedChecks)
                    .failedChecks(failedChecks)
                    .pendingChecks(pendingChecks)
                    .failedCompliance(failedChecks)
                    .pendingAppointments(pendingAppointments)
                    .attentionNeeded(pendingAppointments + failedChecks)
                    .build();
        } catch (Exception e) {
            log.warn("Failed to aggregate compliance metrics directly from MySQL: {}", e.getMessage());
            return null;
        }
    }

    private long queryCount(String sql) {
        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        if (count == null) {
            throw new IllegalStateException("Database count query returned no value");
        }
        return count;
    }

    private ComplianceSummary summarizeCompliance(List<ComplianceDTO> complianceRecords, long pendingAppointments) {
        long passedChecks = complianceRecords.stream().filter(c -> hasStatus(c.getResult(), "PASS", "PASSED")).count();
        long failedChecks = complianceRecords.stream().filter(c -> hasStatus(c.getResult(), "FAIL", "FAILED")).count();
        long pendingChecks = complianceRecords.stream()
                .filter(c -> hasStatus(c.getResult(), "PENDING", "OPEN", "IN_PROGRESS", "IN-PROGRESS", "IN PROGRESS"))
                .count();
        long totalChecks = complianceRecords.size();
        long openChecks = pendingChecks;

        return ComplianceSummary.builder()
                .totalChecks(totalChecks)
                .openChecks(openChecks)
                .passedChecks(passedChecks)
                .failedChecks(failedChecks)
                .pendingChecks(pendingChecks)
                .failedCompliance(failedChecks)
                .pendingAppointments(pendingAppointments)
                .attentionNeeded(pendingAppointments + failedChecks)
                .build();
    }

    private boolean hasStatus(String actual, String... expectedStatuses) {
        if (actual == null) {
            return false;
        }
        String normalizedActual = normalizeStatus(actual);
        for (String expected : expectedStatuses) {
            if (normalizedActual.equals(normalizeStatus(expected))) {
                return true;
            }
        }
        return false;
    }

    private String normalizeStatus(String status) {
        return status.trim()
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);
    }

    // -----------------------------------------------------------------------
    // Generate and persist a report snapshot
    // -----------------------------------------------------------------------
    @Transactional
    public ReportResponse generateReport(ReportRequest request, Integer userId) {
        log.info("Generating report type={} title='{}' by user={}", request.getType(), request.getTitle(), userId);

        String type = request.getType().toUpperCase();
        if (!VALID_TYPES.contains(type)) {
            throw new BadRequestException(String.format(
                    "Invalid report type '%s'. Allowed types are: %s.", request.getType(), VALID_TYPES));
        }

        // Build the JSON data payload based on report type
        String jsonData;
        try {
            Object data = switch (type) {
                case "SUMMARY" -> getDashboardSummary();
                case "APPOINTMENT" -> fetchAppointments();
                case "HOSPITAL" -> fetchHospitals();
                case "COMPLIANCE" -> getComplianceSummary();
                case "TREATMENT" -> fetchTreatments();
                default -> getDashboardSummary();
            };
            jsonData = objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            log.error("Failed to serialize report data: {}", e.getMessage());
            jsonData = "{}";
        }

        Report report = new Report();
        report.setTitle(request.getTitle());
        report.setType(type);
        report.setGeneratedBy(userId);
        report.setData(jsonData);

        Report saved = reportRepository.save(report);
        log.info("Report saved id={}", saved.getReportId());

        return toResponse(saved);
    }

    // -----------------------------------------------------------------------
    // List all saved reports
    // -----------------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<ReportResponse> getAllReports() {
        log.info("Fetching all saved reports");
        return reportRepository.findAllByOrderByGeneratedAtDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // Get a single report
    // -----------------------------------------------------------------------
    @Transactional(readOnly = true)
    public ReportResponse getReportById(Integer id) {
        log.info("Fetching report id={}", id);
        return toResponse(findById(id));
    }

    // -----------------------------------------------------------------------
    // Delete a report
    // -----------------------------------------------------------------------
    @Transactional
    public void deleteReport(Integer id) {
        log.info("Deleting report id={}", id);
        Report report = findById(id);
        reportRepository.delete(report);
    }

    // -----------------------------------------------------------------------
    // Helpers — Resilient Feign calls
    // -----------------------------------------------------------------------
    private List<AppointmentDTO> fetchAppointments() {
        try {
            return Objects.requireNonNullElse(appointmentClient.getAllAppointments(), Collections.emptyList());
        } catch (Exception e) {
            log.warn("Failed to fetch appointments: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<HospitalDTO> fetchHospitals() {
        try {
            return Objects.requireNonNullElse(hospitalClient.getAllHospitals(), Collections.emptyList());
        } catch (Exception e) {
            log.warn("Failed to fetch hospitals: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<UserDTO> fetchUsers() {
        try {
            return Objects.requireNonNullElse(userClient.getAllUsers(null), Collections.emptyList());
        } catch (Exception e) {
            log.warn("Failed to fetch users: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<ComplianceDTO> fetchCompliance() {
        try {
            return Objects.requireNonNullElse(complianceClient.getAllCompliance(), Collections.emptyList());
        } catch (Exception e) {
            log.warn("Failed to fetch compliance records: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<TreatmentDTO> fetchTreatments() {
        try {
            return Objects.requireNonNullElse(treatmentClient.getAllTreatments(), Collections.emptyList());
        } catch (Exception e) {
            log.warn("Failed to fetch treatments: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private Report findById(Integer id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Report with ID '%d' could not be found.", id)));
    }

    private ReportResponse toResponse(Report r) {
        return new ReportResponse(r.getReportId(), r.getTitle(), r.getType(),
                r.getGeneratedBy(), r.getGeneratedAt(), r.getData());
    }
}
