package com.cognizant.complianceservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cognizant.complianceservice.dao.AuditLogRepository;
import com.cognizant.complianceservice.entity.AuditLog;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditLogService auditLogService;

    @Test
    void logPersistsAuditLogEntry() {
        auditLogService.log(7, "CREATE", "Record-1");

        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    void getAllLogsMapsEntitiesToResponses() {
        AuditLog log = new AuditLog();
        log.setAuditLogID(1);
        log.setUserId(7);
        log.setAction("CREATE");
        log.setResource("Record-1");
        when(auditLogRepository.findAll()).thenReturn(List.of(log));

        assertThat(auditLogService.getAllLogs()).hasSize(1);
    }
}
