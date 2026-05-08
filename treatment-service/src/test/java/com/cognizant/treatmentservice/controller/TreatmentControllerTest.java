package com.cognizant.treatmentservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cognizant.treatmentservice.dto.TreatmentResponse;
import com.cognizant.treatmentservice.exception.ResourceNotFoundException;
import com.cognizant.treatmentservice.security.SecurityService;
import com.cognizant.treatmentservice.service.CustomUserDetailsService;
import com.cognizant.treatmentservice.service.TreatmentService;
import com.cognizant.treatmentservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TreatmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class TreatmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TreatmentService treatmentService;

    @MockitoBean
    private SecurityService securityService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void recordReturnsCreated() throws Exception {
        when(treatmentService.record(any())).thenReturn(new TreatmentResponse());

        mockMvc.perform(post("/api/treatments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patientId\":1,\"diagnosis\":\"Cold\",\"prescription\":\"Rest\",\"status\":\"Active\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void recordReturnsBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/treatments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getByTreatmentIdReturnsNotFound() throws Exception {
        when(treatmentService.getById(99)).thenThrow(new ResourceNotFoundException("missing"));

        mockMvc.perform(get("/api/treatments/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatePatientReturnsServerErrorWhenServiceFails() throws Exception {
        when(treatmentService.updatePatientRecord(any(), any())).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(put("/api/treatments/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diagnosis\":\"Cold\",\"prescription\":\"Rest\",\"status\":\"Active\"}"))
                .andExpect(status().isInternalServerError());
    }
}
