package com.cognizant.complianceservice.service;

import com.cognizant.complianceservice.dao.ComplianceRecordRepository;
import com.cognizant.complianceservice.dto.AuditLogResponse;
import com.cognizant.complianceservice.dto.ComplianceRequest;
import com.cognizant.complianceservice.dto.ComplianceResponse;
import com.cognizant.complianceservice.entity.ComplianceRecord;
import com.cognizant.complianceservice.exception.BadRequestException;
import com.cognizant.complianceservice.exception.ResourceNotFoundException;
import com.cognizant.complianceservice.feignclient.AppointmentClient;
import com.cognizant.complianceservice.feignclient.HospitalClient;
import com.cognizant.complianceservice.feignclient.NotificationClient;
import com.cognizant.complianceservice.feignclient.TreatmentClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceService {

    private static final Set<String> VALID_TYPES = Set.of("Appointment", "Treatment", "Hospital");
    private static final Set<String> VALID_RESULTS = Set.of("Pass", "Fail", "Pending");
    private static final int DAYS_UNTIL_DEADLINE = 7;

    private final ComplianceRecordRepository complianceRepository;
    private final AuditLogService auditLogService;
    private final NotificationClient notificationClient;
    private final HospitalClient hospitalClient;
    private final TreatmentClient treatmentClient;
    private final AppointmentClient appointmentClient;

    // -----------------------------------------------------------------------
    // COMP-001: Create compliance record
    // -----------------------------------------------------------------------
    @Transactional
    public ComplianceResponse create(ComplianceRequest req, Integer officerId) {
        log.info("Creating compliance record type={} entityId={}", req.getType(), req.getEntityId());
        if (!VALID_TYPES.contains(req.getType())) {
            throw new BadRequestException(String.format(
                    "Invalid compliance type '%s'. Allowed types are: %s.",
                    req.getType(), VALID_TYPES));
        }
        validateEntityExists(req.getType(), req.getEntityId());

        ComplianceRecord record = new ComplianceRecord();
        record.setEntityId(req.getEntityId());
        record.setType(req.getType());
        record.setResult(req.getResult());
        record.setNotes(req.getNotes());

        // Sets the deadline date explicitly from the request payload
        record.setDate(req.getDate());

        ComplianceRecord saved = complianceRepository.save(record);

        auditLogService.log(officerId, "CREATE_COMPLIANCE", "ComplianceRecord-" + saved.getComplianceID());
        log.info("Compliance record saved id={}", saved.getComplianceID());

        // Send notification about new compliance requirement
        // Send notification about new compliance requirement
        try {
            String message = String.format("New compliance requirement created for %s (ID: %d). Deadline: %s. Status: %s",
                    saved.getType(), saved.getEntityId(), saved.getDate(), saved.getResult());
            notificationClient.createNotification(
                    saved.getEntityId(),  // userId (assuming entityId is the target user)
                    saved.getComplianceID(),  // entityId
                    message,
                    "COMPLIANCE_CREATED"  // category
            );
            log.info("Notification sent for new compliance record ID: {}", saved.getComplianceID());
        } catch (Exception e) {
            log.error("Failed to send notification for compliance record ID: {}", saved.getComplianceID(), e);
            // Don't fail the transaction if notification fails
        }


        return toResponse(saved);
    }

    // -----------------------------------------------------------------------
    // COMP-001: Update compliance record result and notes
    // -----------------------------------------------------------------------
    @Transactional
    public ComplianceResponse update(Integer id, ComplianceRequest req, Integer officerId) {
        log.info("Updating complianceId={}", id);

        if (req.getResult() != null && !VALID_RESULTS.contains(req.getResult())) {
            throw new BadRequestException(String.format(
                    "Invalid result '%s'. Allowed: %s", req.getResult(), VALID_RESULTS));
        }

        ComplianceRecord record = findById(id);

        if (req.getType() != null && !req.getType().equals(record.getType())) {
            throw new BadRequestException("Compliance Type cannot be changed during updates.");
        }
        if (req.getDate() != null && req.getDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Compliance date cannot be set in the past.");
        }

        String oldResult = record.getResult(); // Store old result for comparison
        record.setResult(req.getResult());
        record.setNotes(req.getNotes());

        // Allows updating the deadline date if a new one is provided
        if (req.getDate() != null) {
            record.setDate(req.getDate());
        }

        ComplianceRecord saved = complianceRepository.save(record);

        auditLogService.log(officerId, "UPDATE_COMPLIANCE", "ComplianceRecord-" + saved.getComplianceID());

        // Send notification if result changed to "Fail"
        // Send notification if result changed to "Fail"
        if (req.getResult() != null && "Fail".equals(req.getResult()) && !oldResult.equals(req.getResult())) {
            try {
                String message = String.format("Compliance check failed for %s (ID: %d). Result: %s. Notes: %s",
                        saved.getType(), saved.getEntityId(), saved.getResult(),
                        saved.getNotes() != null ? saved.getNotes() : "N/A");
                notificationClient.createNotification(
                        saved.getEntityId(),  // userId
                        saved.getComplianceID(),  // entityId
                        message,
                        "COMPLIANCE_FAILED"  // category
                );
                log.info("Notification sent for failed compliance record ID: {}", saved.getComplianceID());
            } catch (Exception e) {
                log.error("Failed to send notification for compliance record ID: {}", saved.getComplianceID(), e);
                // Don't fail the transaction if notification fails
            }
        }


        return toResponse(saved);
    }

    // -----------------------------------------------------------------------
    // COMP-002: Search and filter compliance records
    // -----------------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<ComplianceResponse> search(String type, String result, Integer entityId,
                                           LocalDate startDate, LocalDate endDate) {
        log.info("Searching compliance records type={} result={} entityId={}", type, result, entityId);
        return complianceRepository.search(type, result, entityId, startDate, endDate)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // COMP-003: View all audit logs (read-only)
    // -----------------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogs() {
        log.info("Fetching all audit logs");
        return auditLogService.getAllLogs();
    }

    // -----------------------------------------------------------------------
    // COMP-004: Check and notify approaching deadlines (Scheduled Task)
    // -----------------------------------------------------------------------
    @Scheduled(cron = "0 0 0 * * *") // Runs daily at midnight
    @Transactional
    public void checkAndNotifyApproachingDeadlines() {
        log.info("Starting scheduled task to check for approaching compliance deadlines...");

        try {
            LocalDate today = LocalDate.now();
            LocalDate oneWeekFromNow = today.plusDays(DAYS_UNTIL_DEADLINE);

            List<ComplianceRecord> approachingRecords = complianceRepository
                    .findByDateBetween(today, oneWeekFromNow);

            if (approachingRecords.isEmpty()) {
                log.info("No compliance records with approaching deadlines found.");
                return;
            }

            log.info("Found {} compliance records with approaching deadlines", approachingRecords.size());

            for (ComplianceRecord record : approachingRecords) {
                notifyApproachingDeadline(record, today);
            }

        } catch (Exception e) {
            log.error("Error in scheduled deadline check task", e);
        }
    }

    // -----------------------------------------------------------------------
    // Helper: Notify about approaching deadline
    // -----------------------------------------------------------------------
    private void notifyApproachingDeadline(ComplianceRecord record, LocalDate today) {
        try {
            long daysUntilDeadline = ChronoUnit.DAYS.between(today, record.getDate());

            String message = String.format(
                    "Compliance deadline approaching in %d day(s) for %s (Compliance ID: %d). "
                            + "Entity ID: %d. Please take necessary action.",
                    daysUntilDeadline, record.getType(), record.getComplianceID(), record.getEntityId()
            );

            notificationClient.createNotification(
                    record.getEntityId(),
                    record.getComplianceID(),
                    message,
                    "COMPLIANCE_DEADLINE"
            );

            log.info("Notification sent for compliance record {} (deadline in {} days)",
                    record.getComplianceID(), daysUntilDeadline);

        } catch (Exception e) {
            log.error("Failed to send notification for compliance record {}",
                    record.getComplianceID(), e);
        }
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------
    private ComplianceRecord findById(Integer id) {
        return complianceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Compliance record with ID '%d' could not be found.", id)));
    }

    private void validateEntityExists(String type, Integer entityId) {
        if (entityId == null || entityId <= 0) {
            throw new BadRequestException("Entity ID is required and must be a positive number.");
        }
        try {
            switch (type) {
                case "Hospital" -> hospitalClient.getHospitalById(entityId);
                case "Treatment" -> treatmentClient.getTreatmentById(entityId);
                case "Appointment" -> appointmentClient.getAppointmentById(entityId);
                default -> throw new BadRequestException(String.format(
                        "Invalid compliance type '%s'. Allowed types are: %s.", type, VALID_TYPES));
            }
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new ResourceNotFoundException(
                    String.format("%s with ID '%d' could not be found.", type, entityId));
        }
    }

    private ComplianceResponse toResponse(ComplianceRecord c) {
        return new ComplianceResponse(c.getComplianceID(), c.getEntityId(),
                c.getType(), c.getResult(), c.getDate(), c.getNotes());
    }
}
