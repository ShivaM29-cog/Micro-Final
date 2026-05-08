package com.cognizant.complianceservice.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.cognizant.complianceservice.entity.Audit;
import com.cognizant.complianceservice.entity.AuditLog;
import com.cognizant.complianceservice.entity.ComplianceRecord;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class ComplianceRepositoriesTest {

    @Autowired
    private AuditRepository auditRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private ComplianceRecordRepository complianceRecordRepository;

    @Test
    void auditRepositoryFindsByStatus() {
        Audit audit = new Audit();
        audit.setOfficerId(7);
        audit.setScope("HIPAA");
        audit.setStatus("Scheduled");
        auditRepository.save(audit);

        assertThat(auditRepository.findByStatus("Scheduled")).hasSize(1);
        assertThat(auditRepository.findByStatus("Completed")).isEmpty();
    }

    @Test
    void complianceSearchFiltersByTypeResultEntityAndDateRange() {
        ComplianceRecord record = new ComplianceRecord();
        record.setEntityId(100);
        record.setType("Appointment");
        record.setResult("Pass");
        record.setDate(LocalDate.of(2026, 5, 10));
        record.setNotes("ok");
        complianceRecordRepository.save(record);

        assertThat(complianceRecordRepository.search("Appointment", "Pass", 100, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 31))).hasSize(1);
        assertThat(complianceRecordRepository.search("Hospital", null, null, null, null)).isEmpty();
        assertThat(complianceRecordRepository.findByDateBetween(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 31))).hasSize(1);
    }

    @Test
    void auditLogRepositoryPersistsAuditLog() {
        AuditLog log = new AuditLog();
        log.setUserId(1);
        log.setAction("CREATE");
        log.setResource("ComplianceRecord-1");

        AuditLog saved = auditLogRepository.save(log);

        assertThat(saved.getAuditLogID()).isNotNull();
        assertThat(auditLogRepository.findAll()).hasSize(1);
    }
}
