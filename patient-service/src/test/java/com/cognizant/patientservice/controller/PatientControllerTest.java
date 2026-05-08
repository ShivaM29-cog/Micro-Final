package com.cognizant.patientservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cognizant.patientservice.dto.DocumentResponse;
import com.cognizant.patientservice.dto.PatientResponse;
import com.cognizant.patientservice.dto.PatientResponse1;
import com.cognizant.patientservice.exception.ResourceNotFoundException;
import com.cognizant.patientservice.service.CustomUserDetailsService;
import com.cognizant.patientservice.service.PatientService;
import com.cognizant.patientservice.util.JwtUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PatientController.class)
@AutoConfigureMockMvc(addFilters = false)
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerReturnsOk() throws Exception {
        when(patientService.register(any(), any())).thenReturn(new PatientResponse1());

        mockMvc.perform(post("/api/patients/register/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ravi\",\"dob\":\"1990-01-01\",\"gender\":\"Male\",\"address\":\"Street\",\"contactInfo\":\"9999999999\",\"email\":\"ravi@example.com\",\"password\":\"password\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void uploadDocumentReturnsBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/patients/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPatientByIdReturnsNotFound() throws Exception {
        when(patientService.getPatientById(99)).thenThrow(new ResourceNotFoundException("missing"));

        mockMvc.perform(get("/api/patients/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getDocumentsReturnsOk() throws Exception {
        when(patientService.getDocuments(1)).thenReturn(List.of(new DocumentResponse()));

        mockMvc.perform(get("/api/patients/1/documents"))
                .andExpect(status().isOk());
    }

    @Test
    void updateProfileReturnsServerErrorWhenServiceFails() throws Exception {
        when(patientService.updateProfile(any(), any())).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(put("/api/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"Street\",\"contactInfo\":\"9999999999\"}"))
                .andExpect(status().isInternalServerError());
    }
}
