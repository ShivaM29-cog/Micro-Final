package com.cognizant.complianceservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cognizant.complianceservice.dto.AuditResponse;
import com.cognizant.complianceservice.dto.ComplianceResponse;
import com.cognizant.complianceservice.exception.ResourceNotFoundException;
import com.cognizant.complianceservice.service.AuditService;
import com.cognizant.complianceservice.service.ComplianceService;
import com.cognizant.complianceservice.service.CustomUserDetailsService;
import com.cognizant.complianceservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({ComplianceController.class, AuditController.class})
@AutoConfigureMockMvc(addFilters = false)
class ComplianceControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComplianceService complianceService;

    @MockitoBean
    private AuditService auditService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void createComplianceReturnsCreated() throws Exception {
        when(complianceService.create(any(), any())).thenReturn(new ComplianceResponse());

        mockMvc.perform(post("/api/compliance?officerId=7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"entityId\":1,\"type\":\"Appointment\",\"result\":\"Pending\",\"date\":\"2026-05-10\",\"notes\":\"notes\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void createComplianceReturnsBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/compliance?officerId=7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateComplianceReturnsNotFound() throws Exception {
        when(complianceService.update(any(), any(), any())).thenThrow(new ResourceNotFoundException("missing"));

        mockMvc.perform(put("/api/compliance/99?officerId=7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"entityId\":1,\"type\":\"Appointment\",\"result\":\"Pending\",\"date\":\"2026-05-10\",\"notes\":\"notes\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAuditReturnsCreated() throws Exception {
        when(auditService.create(any())).thenReturn(new AuditResponse());

        mockMvc.perform(post("/api/audits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"officerId\":7,\"scope\":\"HIPAA\",\"findings\":\"none\",\"status\":\"Scheduled\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void getAuditReturnsServerErrorWhenServiceFails() throws Exception {
        when(auditService.getById(1)).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(get("/api/audits/1"))
                .andExpect(status().isInternalServerError());
    }
}
