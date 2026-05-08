package com.cognizant.userservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cognizant.userservice.dto.PatientResponse;
import com.cognizant.userservice.dto.UserResponse;
import com.cognizant.userservice.exception.ResourceNotFoundException;
import com.cognizant.userservice.service.CustomUserDetailsService;
import com.cognizant.userservice.service.UserService;
import com.cognizant.userservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerReturnsCreated() throws Exception {
        when(userService.register(any())).thenReturn(new PatientResponse());

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ravi\",\"dob\":\"1990-01-01\",\"gender\":\"Male\",\"address\":\"Street\",\"contactInfo\":\"9999999999\",\"email\":\"ravi@example.com\",\"password\":\"password\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void registerReturnsBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUserByIdReturnsNotFound() throws Exception {
        when(userService.getUserResponseById(99)).thenThrow(new ResourceNotFoundException("missing"));

        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateStatusReturnsOk() throws Exception {
        when(userService.updateStatus(any(), any(), any())).thenReturn(new UserResponse());

        mockMvc.perform(put("/users/1/status?adminId=99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void updateProfileReturnsServerErrorWhenServiceFails() throws Exception {
        when(userService.updateUserProfile(any(), any())).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(put("/users/1/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"Street\",\"contactInfo\":\"9999999999\"}"))
                .andExpect(status().isInternalServerError());
    }
}
