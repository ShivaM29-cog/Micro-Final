package com.cognizant.appointmentservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cognizant.appointmentservice.dto.AppointmentDTO;
import com.cognizant.appointmentservice.exception.ResourceNotFoundException;
import com.cognizant.appointmentservice.service.AppointmentService;
import com.cognizant.appointmentservice.service.CustomUserDetailsService;
import com.cognizant.appointmentservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AppointmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentService appointmentService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void bookAppointmentReturnsCreated() throws Exception {
        when(appointmentService.bookAppointmentForPatient(any(), any(), any())).thenReturn(new AppointmentDTO());

        mockMvc.perform(post("/api/appointments/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .principal(new TestingAuthenticationToken("patient@example.com", "n/a"))
                        .content("{\"patientid\":1,\"scheduleid\":2,\"requestedTime\":\"09:00:00\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void bookAppointmentReturnsBadRequestForMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/api/appointments/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAppointmentByIdReturnsNotFound() throws Exception {
        when(appointmentService.getAppointmentById(99)).thenThrow(new ResourceNotFoundException("missing"));

        mockMvc.perform(get("/api/appointments/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void confirmAppointmentReturnsRequestErrorWhenServiceFails() throws Exception {
        doThrow(new RuntimeException("boom")).when(appointmentService).confirmAppointment(1);

        mockMvc.perform(put("/api/appointments/1/confirm")
                        .principal(new TestingAuthenticationToken("admin@example.com", "n/a")))
                .andExpect(status().isBadRequest());
    }
}
