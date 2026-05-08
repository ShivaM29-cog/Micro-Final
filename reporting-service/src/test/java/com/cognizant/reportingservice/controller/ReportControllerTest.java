package com.cognizant.reportingservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cognizant.reportingservice.dto.DashboardSummary;
import com.cognizant.reportingservice.dto.ReportResponse;
import com.cognizant.reportingservice.exception.ResourceNotFoundException;
import com.cognizant.reportingservice.service.CustomUserDetailsService;
import com.cognizant.reportingservice.service.ReportService;
import com.cognizant.reportingservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReportController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void dashboardReturnsOk() throws Exception {
        when(reportService.getDashboardSummary()).thenReturn(DashboardSummary.builder().totalAppointments(1).build());

        mockMvc.perform(get("/api/reports/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    void generateReportReturnsCreated() throws Exception {
        when(reportService.generateReport(any(), any())).thenReturn(new ReportResponse());

        mockMvc.perform(post("/api/reports?userId=1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Summary\",\"type\":\"SUMMARY\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void generateReportReturnsBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/reports?userId=1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getReportByIdReturnsNotFound() throws Exception {
        when(reportService.getReportById(99)).thenThrow(new ResourceNotFoundException("missing"));

        mockMvc.perform(get("/api/reports/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReportReturnsServerErrorWhenServiceFails() throws Exception {
        doThrow(new RuntimeException("boom")).when(reportService).deleteReport(1);

        mockMvc.perform(delete("/api/reports/1"))
                .andExpect(status().isInternalServerError());
    }
}
