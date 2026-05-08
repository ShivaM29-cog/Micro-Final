package com.cognizant.patientservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cognizant.patientservice.dao.PatientDocumentRepository;
import com.cognizant.patientservice.dao.PatientRepository;
import com.cognizant.patientservice.dto.DocumentStatusRequest;
import com.cognizant.patientservice.dto.DocumentUploadRequest;
import com.cognizant.patientservice.dto.PatientRegisterRequest;
import com.cognizant.patientservice.entity.Patient;
import com.cognizant.patientservice.entity.PatientDocument;
import com.cognizant.patientservice.exception.BadRequestException;
import com.cognizant.patientservice.exception.ResourceNotFoundException;
import com.cognizant.patientservice.feignclient.UserClient;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepo;

    @Mock
    private PatientDocumentRepository docRepo;

    @Mock
    private UserClient userClient;

    @InjectMocks
    private PatientService patientService;

    @Test
    void registerCreatesPendingPatient() {
        when(patientRepo.findByContactInfo("9999999999")).thenReturn(List.of());
        when(patientRepo.save(any(Patient.class))).thenReturn(new Patient(1, 7, "Ravi", LocalDate.of(1990, 1, 1), "Male", "Street", "9999999999", "Pending"));

        assertThat(patientService.register(registerRequest(), 7).getStatus()).isEqualTo("Pending");
    }

    @Test
    void registerRejectsDuplicatePhone() {
        when(patientRepo.findByContactInfo("9999999999")).thenReturn(List.of(new Patient()));

        assertThatThrownBy(() -> patientService.register(registerRequest(), 7))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("This email/phone number already exists. Please try logging in instead.");
    }

    @Test
    void uploadDocumentRejectsMissingPatient() {
        DocumentUploadRequest request = new DocumentUploadRequest();
        request.setPatientID(404);
        request.setDocType("IDProof");
        request.setFileURI("file://id.pdf");
        when(patientRepo.findById(404)).thenReturn(Optional.empty());
        when(patientRepo.findByUserID(404)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.uploadDocument(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateDocumentStatusRejectsInvalidStatus() {
        PatientDocument document = new PatientDocument();
        document.setDocumentID(1);
        when(docRepo.findById(1)).thenReturn(Optional.of(document));
        DocumentStatusRequest request = new DocumentStatusRequest();
        request.setStatus("UNKNOWN");

        assertThatThrownBy(() -> patientService.updateDocumentStatus(1, request))
                .isInstanceOf(BadRequestException.class);
    }

    private PatientRegisterRequest registerRequest() {
        PatientRegisterRequest request = new PatientRegisterRequest();
        request.setName("Ravi");
        request.setDob("1990-01-01");
        request.setGender("Male");
        request.setAddress("Street");
        request.setContactInfo("9999999999");
        request.setEmail("ravi@example.com");
        request.setPassword("password");
        return request;
    }
}
