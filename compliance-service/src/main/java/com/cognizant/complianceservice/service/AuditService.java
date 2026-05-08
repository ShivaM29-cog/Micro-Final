package com.cognizant.complianceservice.service;

import com.cognizant.complianceservice.dao.AuditRepository;
import com.cognizant.complianceservice.dto.AuditRequest;
import com.cognizant.complianceservice.dto.AuditResponse;
import com.cognizant.complianceservice.dto.User;
import com.cognizant.complianceservice.entity.Audit;
import com.cognizant.complianceservice.feignclient.UserClient;
import com.cognizant.complianceservice.exception.BadRequestException;
import com.cognizant.complianceservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditRepository auditRepository;
    private final AuditLogService auditLogService;
    private final UserClient userClient; // INJECTED FEIGN CLIENT

    // AUDT-001: Create audit, default status = Scheduled
    @Transactional
    public AuditResponse create(AuditRequest req) {
        log.info("Creating audit scope={} officerId={}", req.getScope(), req.getOfficerId());

        Audit audit = new Audit();
        audit.setOfficerId(req.getOfficerId());
        audit.setScope(req.getScope());
        audit.setFindings(req.getFindings());
        audit.setStatus("Scheduled");

        Audit saved = auditRepository.save(audit);

        auditLogService.log(req.getOfficerId(), "CREATE_AUDIT", "Audit-" + saved.getAuditID());
        log.info("Audit created id={}", saved.getAuditID());
        return toResponse(saved);
    }

    // AUDT-001: Update findings and status
    @Transactional
    public AuditResponse update(Integer auditId, AuditRequest req, Integer requesterId) {
        log.info("Updating auditId={} by requesterId={}", auditId, requesterId);
        Audit audit = findById(auditId);

        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            validateTransition(audit.getStatus(), req.getStatus());
            audit.setStatus(req.getStatus());
        }
        if (req.getFindings() != null) {
            audit.setFindings(req.getFindings());
        }

        Audit saved = auditRepository.save(audit);

        auditLogService.log(requesterId, "UPDATE_AUDIT", "Audit-" + saved.getAuditID());
        return toResponse(saved);
    }

    // AUDT-002: List all audits with optional status filter
    @Transactional(readOnly = true)
    public List<AuditResponse> getAll(String status) {
        log.info("Listing audits status={}", status);
        List<Audit> audits = (status != null && !status.isBlank())
                ? auditRepository.findByStatus(status)
                : auditRepository.findAll();
        return audits.stream().map(this::toResponse).collect(Collectors.toList());
    }

    // AUDT-002: View full details
    @Transactional(readOnly = true)
    public AuditResponse getById(Integer auditId) {
        return toResponse(findById(auditId));
    }

    // UPDATED EXCEPTION MESSAGE
    private void validateTransition(String from, String to) {
        boolean valid = switch (from) {
            case "Scheduled"   -> List.of("Scheduled", "In-Progress").contains(to);
            case "In-Progress" -> List.of("In-Progress", "Completed").contains(to);
            case "Completed"   -> to.equals("Completed");
            default -> false;
        };

        if (!valid) {
            throw new BadRequestException(String.format(
                    "Invalid status transition from '%s' to '%s'. Allowed flow is: Scheduled → In-Progress → Completed.",
                    from, to));
        }
    }

    // UPDATED EXCEPTION MESSAGE
    private Audit findById(Integer id) {
        return auditRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Audit with ID '%d' could not be found.", id)));
    }

    // UPDATED TO USE FEIGN CLIENT FOR OFFICER NAME
    private AuditResponse toResponse(Audit a) {
        String officerName = "Unknown User";

        try {
            User user = userClient.getUserById(a.getOfficerId());
            if (user != null && user.getName() != null) {
                officerName = user.getName();
            }
        } catch (Exception e) {
            log.warn("Could not fetch user details from USER-SERVICE for officerId: {}", a.getOfficerId());
        }

        return new AuditResponse(
                a.getAuditID(),
                a.getOfficerId(),
                officerName,
                a.getScope(),
                a.getFindings(),
                a.getDate(),
                a.getStatus()
        );
    }
}