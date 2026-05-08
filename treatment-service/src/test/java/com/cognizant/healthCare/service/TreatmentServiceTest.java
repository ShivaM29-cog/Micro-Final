//package com.cognizant.healthCare.service;
//
//
//
//import com.cognizant.treatmentservice.client.PatientClient;
//import com.cognizant.treatmentservice.client.UserClient;
//import com.cognizant.treatmentservice.dao.MedicalRecordRepository;
//import com.cognizant.treatmentservice.dao.TreatmentRepository;
//import com.cognizant.treatmentservice.dto.*;
//import com.cognizant.treatmentservice.entity.MedicalRecord;
//import com.cognizant.treatmentservice.entity.Treatment;
//import com.cognizant.treatmentservice.service.TreatmentService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//
//import java.util.Optional;
//import java.util.Collections;
//import java.util.List;
//
//import static org.mockito.Mockito.*;
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringBootTest
//class TreatmentServiceTest {
//
//    @Autowired
//    private TreatmentService treatmentService;
//
//    @MockBean
//    private TreatmentRepository treatmentRepository;
//
//    @MockBean
//    private MedicalRecordRepository medicalRecordRepository;
//
//    @MockBean
//    private PatientClient patientClient;
//
//    @MockBean
//    private UserClient userClient;
//
//    @Test
//    void testRecordTreatment() {
//        TreatmentRequest req = new TreatmentRequest();
//        req.setPatientId(1);
//        req.setDoctorId(2);
//        req.setDiagnosis("Cold");
//        req.setPrescription("Rest");
//        req.setTreatmentNotes("Drink fluids");
//        req.setStatus("Ongoing");
//
//        PatientDTO patient = new PatientDTO(1, "John Doe");
//        UserDTO doctor = new UserDTO(2, "Dr. Smith", "Doctor");
//
//        when(patientClient.getPatientById(1)).thenReturn(patient);
//        when(userClient.getUserById(2)).thenReturn(doctor);
//        when(treatmentRepository.save(any(Treatment.class))).thenAnswer(inv -> {
//            Treatment t = inv.getArgument(0);
//            t.setTreatmentID(100);
//            return t;
//        });
//        when(medicalRecordRepository.findByPatientId(1)).thenReturn(Optional.empty());
//
//        TreatmentResponse response = treatmentService.record(req);
//
//        assertEquals("Cold", response.getDiagnosis());
//        assertEquals("John Doe", response.getPatientName());
//        assertEquals("Dr. Smith", response.getDoctorName());
//        verify(treatmentRepository, times(1)).save(any(Treatment.class));
//        verify(medicalRecordRepository, times(1)).save(any(MedicalRecord.class));
//    }
//
//    @Test
//    void testGetByPatient() {
//        Treatment treatment = new Treatment();
//        treatment.setTreatmentID(101);
//        treatment.setPatientId(1);
//        treatment.setDoctorId(2);
//        treatment.setDiagnosis("Flu");
//        treatment.setStatus("Recovered");
//
//        PatientDTO patient = new PatientDTO(1, "John Doe");
//        UserDTO doctor = new UserDTO(2, "Dr. Smith", "Doctor");
//
//        when(patientClient.getPatientById(1)).thenReturn(patient);
//        when(userClient.getUserById(2)).thenReturn(doctor);
//        when(treatmentRepository.findByPatientId(1)).thenReturn(Collections.singletonList(treatment));
//
//        List<TreatmentResponse> responses = treatmentService.getByPatient(1);
//
//        assertEquals(1, responses.size());
//        assertEquals("Flu", responses.get(0).getDiagnosis());
//        assertEquals("John Doe", responses.get(0).getPatientName());
//    }
//
//    @Test
//    void testUpdateStatus() {
//        Treatment treatment = new Treatment();
//        treatment.setTreatmentID(200);
//        treatment.setPatientId(1);
//        treatment.setDoctorId(2);
//        treatment.setDiagnosis("Injury");
//        treatment.setStatus("Ongoing");
//
//        PatientDTO patient = new PatientDTO(1, "John Doe");
//        UserDTO doctor = new UserDTO(2, "Dr. Smith", "Doctor");
//
//        when(treatmentRepository.findById(200)).thenReturn(Optional.of(treatment));
//        when(treatmentRepository.save(any(Treatment.class))).thenReturn(treatment);
//        when(patientClient.getPatientById(1)).thenReturn(patient);
//        when(userClient.getUserById(2)).thenReturn(doctor);
//
//        TreatmentResponse response = treatmentService.updateStatus(200, "Recovered");
//
//        assertEquals("Recovered", response.getStatus());
//        assertEquals("John Doe", response.getPatientName());
//        assertEquals("Dr. Smith", response.getDoctorName());
//    }
//
//    @Test
//    void testUpdatePatientRecordWithDoctorRole() {
//        PatientUpdateRequest req = new PatientUpdateRequest();
//        req.setUpdaterId(2);
//
//        UserDTO updater = new UserDTO(2, "Dr. Smith", "Doctor");
//        PatientResponse patientResponse = new PatientResponse();
//        patientResponse.setPatientId(1);
//        patientResponse.setName("John Doe");
//
//        when(userClient.getUserById(2)).thenReturn(updater);
//        when(patientClient.updatePatient(1, req)).thenReturn(patientResponse);
//
//        PatientResponse response = treatmentService.updatePatientRecord(1, req);
//
//        assertEquals("John Doe", response.getName());
//    }
//
//    @Test
//    void testUpdatePatientRecordUnauthorized() {
//        PatientUpdateRequest req = new PatientUpdateRequest();
//        req.setUpdaterId(3);
//
//        UserDTO updater = new UserDTO(3, "Nurse Joy", "Nurse");
//        when(userClient.getUserById(3)).thenReturn(updater);
//
//        assertThrows(RuntimeException.class, () -> treatmentService.updatePatientRecord(1, req));
//    }
//}
