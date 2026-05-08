package com.cognizant.treatmentservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cognizant.treatmentservice.client.PatientClient;
import com.cognizant.treatmentservice.client.UserClient;
import com.cognizant.treatmentservice.dao.MedicalRecordRepository;
import com.cognizant.treatmentservice.dao.TreatmentRepository;
import com.cognizant.treatmentservice.dto.PatientDTO;
import com.cognizant.treatmentservice.dto.PatientUpdateRequest;
import com.cognizant.treatmentservice.dto.TreatmentRequest;
import com.cognizant.treatmentservice.dto.UserDTO;
import com.cognizant.treatmentservice.entity.Treatment;
import com.cognizant.treatmentservice.exception.ExternalServiceException;
import com.cognizant.treatmentservice.exception.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class TreatmentServiceTest {

    @Mock
    private TreatmentRepository treatmentRepository;
    @Mock
    private MedicalRecordRepository medicalRecordRepository;
    @Mock
    private PatientClient patientClient;
    @Mock
    private UserClient userClient;

    @InjectMocks
    private TreatmentService treatmentService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void recordCreatesTreatmentForAuthenticatedDoctor() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("doctor@example.com", "n/a"));
        UserDTO doctor = new UserDTO(20, "Dr Rao", "DOCTOR", "doctor@example.com");
        PatientDTO patient = new PatientDTO();
        patient.setPatientID(10);
        patient.setName("Ravi");
        when(userClient.getUserByEmail("doctor@example.com")).thenReturn(doctor);
        when(patientClient.getPatientById(10)).thenReturn(patient);
        when(treatmentRepository.save(any(Treatment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(treatmentService.record(request()).getDoctorName()).isEqualTo("Dr Rao");
    }

    @Test
    void recordRejectsNullRequest() {
        assertThatThrownBy(() -> treatmentService.record(null))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessageContaining("mandatory");
    }

    @Test
    void updatePatientRecordRejectsUnauthorizedDoctor() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("other@example.com", "n/a"));
        Treatment treatment = treatment();
        treatment.setDoctorId(20);
        when(treatmentRepository.findById(1)).thenReturn(Optional.of(treatment));
        when(userClient.getUserByEmail("other@example.com")).thenReturn(new UserDTO(99, "Other", "DOCTOR", "other@example.com"));

        assertThatThrownBy(() -> treatmentService.updatePatientRecord(1, updateRequest()))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessageContaining("Denied");
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(treatmentRepository.findById(404)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> treatmentService.getById(404))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getByPatientReturnsTreatments() {
        PatientDTO patient = new PatientDTO();
        patient.setName("Ravi");
        when(patientClient.getPatientById(10)).thenReturn(patient);
        when(treatmentRepository.findByPatientId(10)).thenReturn(List.of(treatment()));

        assertThat(treatmentService.getByPatient(10)).hasSize(1);
    }

    private TreatmentRequest request() {
        TreatmentRequest request = new TreatmentRequest();
        request.setPatientId(10);
        request.setDiagnosis("Cold");
        request.setPrescription("Rest");
        request.setStatus("Active");
        return request;
    }

    private PatientUpdateRequest updateRequest() {
        PatientUpdateRequest request = new PatientUpdateRequest();
        request.setDiagnosis("Cold");
        request.setPrescription("Rest");
        request.setStatus("Active");
        return request;
    }

    private Treatment treatment() {
        Treatment treatment = new Treatment();
        treatment.setTreatmentID(1);
        treatment.setPatientId(10);
        treatment.setDoctorId(20);
        treatment.setDiagnosis("Cold");
        treatment.setPrescription("Rest");
        treatment.setStatus("Active");
        return treatment;
    }
}
