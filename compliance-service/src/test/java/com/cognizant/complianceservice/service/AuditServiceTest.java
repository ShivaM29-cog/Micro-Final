package com.cognizant.complianceservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cognizant.complianceservice.dao.AuditRepository;
import com.cognizant.complianceservice.dto.AuditRequest;
import com.cognizant.complianceservice.entity.Audit;
import com.cognizant.complianceservice.exception.BadRequestException;
import com.cognizant.complianceservice.exception.ResourceNotFoundException;
import com.cognizant.complianceservice.feignclient.UserClient;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AuditRepository auditRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private UserClient userClient;

    @InjectMocks
    private AuditService auditService;

    @Test
    void createSetsScheduledStatusAndLogsAudit() {
        when(auditRepository.save(any(Audit.class))).thenAnswer(invocation -> {
            Audit audit = invocation.getArgument(0);
            audit.setAuditID(1);
            return audit;
        });

        assertThat(auditService.create(request("Scheduled")).getStatus()).isEqualTo("Scheduled");
        verify(auditLogService).log(7, "CREATE_AUDIT", "Audit-1");
    }

    @Test
    void updateRejectsInvalidStatusTransition() {
        Audit audit = new Audit();
        audit.setAuditID(1);
        audit.setOfficerId(7);
        audit.setScope("HIPAA");
        audit.setStatus("Scheduled");
        when(auditRepository.findById(1)).thenReturn(Optional.of(audit));

        assertThatThrownBy(() -> auditService.update(1, request("Completed"), 7))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(auditRepository.findById(404)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> auditService.getById(404))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private AuditRequest request(String status) {
        AuditRequest request = new AuditRequest();
        request.setOfficerId(7);
        request.setScope("HIPAA");
        request.setFindings("findings");
        request.setStatus(status);
        return request;
    }
}
