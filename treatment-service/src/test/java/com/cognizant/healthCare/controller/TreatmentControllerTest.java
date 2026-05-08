//package com.cognizant.healthCare.controller;
//
//import com.cognizant.treatmentservice.controller.TreatmentController;
//import com.cognizant.treatmentservice.dto.*;
//import com.cognizant.treatmentservice.service.TreatmentService;
//import com.cognizant.treatmentservice.client.PatientClient;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.util.Collections;
//
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(TreatmentController.class)
//class TreatmentControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private TreatmentService treatmentService;
//
//    @MockBean
//    private PatientClient patientClient;
//
//    @Test
//    void testGetPatientHistory() throws Exception {
//        MedicalHistoryDTO history = new MedicalHistoryDTO();
//        history.setPatientId(1);
//        history.setPatientName("John Doe");
//
//        when(treatmentService.buildHistory(1)).thenReturn(history);
//
//        mockMvc.perform(get("/api/treatments/1/history"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.patientName").value("John Doe"));
//    }
//
//    @Test
//    void testGetPatientSummary() throws Exception {
//        MedicalSummaryDTO summary = new MedicalSummaryDTO();
//        summary.setPatientId(1);
//        summary.setSummaryDetails("Latest diagnosis: Flu, Status: Recovered");
//
//        when(treatmentService.buildSummary(1)).thenReturn(summary);
//
//        mockMvc.perform(get("/api/treatments/1/summary"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.summaryDetails").value("Latest diagnosis: Flu, Status: Recovered"));
//    }
//
//    @Test
//    void testRecordTreatment() throws Exception {
//        TreatmentRequest req = new TreatmentRequest();
//        req.setPatientId(1);
//        req.setDoctorId(2);
//        req.setDiagnosis("Cold");
//
//        TreatmentResponse response = new TreatmentResponse();
//        response.setDiagnosis("Cold");
//        response.setPatientName("John Doe");
//        response.setDoctorName("Dr. Smith");
//
//        when(treatmentService.record(req)).thenReturn(response);
//
//        mockMvc.perform(post("/api/treatments")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"patientId\":1,\"doctorId\":2,\"diagnosis\":\"Cold\"}"))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.diagnosis").value("Cold"));
//    }
//
//    @Test
//    void testGetByPatient() throws Exception {
//        TreatmentResponse response = new TreatmentResponse();
//        response.setDiagnosis("Cold");
//        response.setPatientName("John Doe");
//        response.setDoctorName("Dr. Smith");
//
//        when(treatmentService.getByPatient(1)).thenReturn(Collections.singletonList(response));
//
//        mockMvc.perform(get("/api/treatments/patient/1"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].diagnosis").value("Cold"));
//    }
//
//    @Test
//    void testUpdatePatientRecord() throws Exception {
//        PatientUpdateRequest req = new PatientUpdateRequest();
//        req.setUpdaterId(2);
//
//        PatientResponse response = new PatientResponse();
//        response.setPatientId(1);
//        response.setName("John Doe");
//
//        when(treatmentService.updatePatientRecord(1, req)).thenReturn(response);
//
//        mockMvc.perform(put("/api/treatments/patients/1")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"updaterId\":2}"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.name").value("John Doe"));
//    }
//}
