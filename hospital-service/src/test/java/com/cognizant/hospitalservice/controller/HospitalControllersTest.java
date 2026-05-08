package com.cognizant.hospitalservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cognizant.hospitalservice.dto.HospitalResponse;
import com.cognizant.hospitalservice.dto.ResourceResponse;
import com.cognizant.hospitalservice.exception.ResourceNotFoundException;
import com.cognizant.hospitalservice.service.CustomUserDetailsService;
import com.cognizant.hospitalservice.service.HospitalService;
import com.cognizant.hospitalservice.service.ResourceService;
import com.cognizant.hospitalservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({HospitalController.class, ResourceController.class})
@AutoConfigureMockMvc(addFilters = false)
class HospitalControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HospitalService hospitalService;

    @MockitoBean
    private ResourceService resourceService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void createHospitalReturnsCreated() throws Exception {
        when(hospitalService.create(any())).thenReturn(new HospitalResponse());

        mockMvc.perform(post("/api/hospitals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"City Care\",\"location\":\"Chennai\",\"capacity\":100,\"status\":\"ACTIVE\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void createHospitalReturnsBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/hospitals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"capacity\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getHospitalReturnsNotFound() throws Exception {
        when(hospitalService.getById(99)).thenThrow(new ResourceNotFoundException("missing"));

        mockMvc.perform(get("/api/hospitals/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createResourceReturnsCreated() throws Exception {
        when(resourceService.add(any())).thenReturn(new ResourceResponse());

        mockMvc.perform(post("/api/resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hospitalID\":1,\"type\":\"beds\",\"quantity\":10,\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void deleteResourceReturnsServerErrorWhenServiceFails() throws Exception {
        doThrow(new RuntimeException("boom")).when(resourceService).delete(1);

        mockMvc.perform(delete("/api/resources/1"))
                .andExpect(status().isInternalServerError());
    }
}
