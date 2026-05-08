package com.cognizant.complianceservice.service;

import com.cognizant.complianceservice.dao.AuditLogRepository;
import com.cognizant.complianceservice.dto.AuditLogResponse;
import com.cognizant.complianceservice.entity.AuditLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    // Uncommented and updated for microservices - no User lookup required!
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(Integer userId, String action, String resource) {
        AuditLog entry = new AuditLog();
        entry.setAction(action);
        entry.setResource(resource);
        entry.setUserId(userId);

        auditLogRepository.save(entry);
        log.debug("AuditLog written: userId={} action={} resource={}", userId, action, resource);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAllLogs() {
        return auditLogRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private AuditLogResponse toResponse(AuditLog l) {
        return new AuditLogResponse(
                l.getAuditLogID(),
                l.getUserId(),
                "Name fetch requires FeignClient to user-service", // Placeholder
                l.getAction(),
                l.getResource(),
                l.getTimestamp()
        );
    }
}
//