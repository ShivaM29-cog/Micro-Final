package com.cognizant.complianceservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cognizant.complianceservice.dao.ComplianceRecordRepository;
import com.cognizant.complianceservice.dto.ComplianceRequest;
import com.cognizant.complianceservice.entity.ComplianceRecord;
import com.cognizant.complianceservice.exception.BadRequestException;
import com.cognizant.complianceservice.exception.ResourceNotFoundException;
import com.cognizant.complianceservice.feignclient.AppointmentClient;
import com.cognizant.complianceservice.feignclient.HospitalClient;
import com.cognizant.complianceservice.feignclient.NotificationClient;
import com.cognizant.complianceservice.feignclient.TreatmentClient;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ComplianceServiceTest {

    @Mock
    private ComplianceRecordRepository complianceRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private NotificationClient notificationClient;
    @Mock
    private HospitalClient hospitalClient;
    @Mock
    private TreatmentClient treatmentClient;
    @Mock
    private AppointmentClient appointmentClient;

    @InjectMocks
    private ComplianceService complianceService;

    @Test
    void createValidatesEntityAndSavesRecord() {
        when(appointmentClient.getAppointmentById(100)).thenReturn(new Object());
        when(complianceRepository.save(any(ComplianceRecord.class))).thenAnswer(invocation -> {
            ComplianceRecord record = invocation.getArgument(0);
            record.setComplianceID(1);
            return record;
        });

        assertThat(complianceService.create(request("Appointment", LocalDate.now().plusDays(1)), 7).getComplianceID()).isEqualTo(1);
        verify(auditLogService).log(7, "CREATE_COMPLIANCE", "ComplianceRecord-1");
    }

    @Test
    void createRejectsUnknownEntity() {
        when(hospitalClient.getHospitalById(999)).thenThrow(new RuntimeException("missing"));

        assertThatThrownBy(() -> complianceService.create(request("Hospital", LocalDate.now().plusDays(1)), 7))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateRejectsPastDate() {
        ComplianceRecord record = record();
        when(complianceRepository.findById(1)).thenReturn(Optional.of(record));

        assertThatThrownBy(() -> complianceService.update(1, request("Appointment", LocalDate.now().minusDays(1)), 7))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("past");
    }

    @Test
    void updateRejectsComplianceTypeChange() {
        ComplianceRecord record = record();
        when(complianceRepository.findById(1)).thenReturn(Optional.of(record));

        assertThatThrownBy(() -> complianceService.update(1, request("Hospital", LocalDate.now().plusDays(1)), 7))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("cannot be changed");
    }

    private ComplianceRequest request(String type, LocalDate date) {
        ComplianceRequest request = new ComplianceRequest();
        request.setEntityId(100);
        request.setType(type);
        request.setResult("Pending");
        request.setDate(date);
        request.setNotes("notes");
        return request;
    }

    private ComplianceRecord record() {
        ComplianceRecord record = new ComplianceRecord();
        record.setComplianceID(1);
        record.setEntityId(100);
        record.setType("Appointment");
        record.setResult("Pending");
        record.setDate(LocalDate.now().plusDays(2));
        record.setNotes("notes");
        return record;
    }
}
