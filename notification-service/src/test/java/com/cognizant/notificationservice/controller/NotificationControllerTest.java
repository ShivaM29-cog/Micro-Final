package com.cognizant.notificationservice.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cognizant.notificationservice.dto.NotificationDTO;
import com.cognizant.notificationservice.service.CustomUserDetailsService;
import com.cognizant.notificationservice.service.NotificationService;
import com.cognizant.notificationservice.util.JwtUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getNotificationsByUserReturnsOk() throws Exception {
        when(notificationService.getNotificationsByUserId(1)).thenReturn(List.of(new NotificationDTO()));

        mockMvc.perform(get("/api/notifications/user/1"))
                .andExpect(status().isOk());
    }

    @Test
    void createNotificationReturnsCreated() throws Exception {
        when(notificationService.createNotification(1, 2, "hello", "INFO")).thenReturn(new NotificationDTO());

        mockMvc.perform(post("/api/notifications/create")
                        .param("userId", "1")
                        .param("entityId", "2")
                        .param("message", "hello")
                        .param("category", "INFO"))
                .andExpect(status().isCreated());
    }

    @Test
    void createNotificationReturnsServerErrorWhenRequiredParamMissing() throws Exception {
        mockMvc.perform(post("/api/notifications/create")
                        .param("userId", "1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void markAsReadReturnsRequestErrorWhenServiceFails() throws Exception {
        doThrow(new RuntimeException("missing")).when(notificationService).markAsRead(99);

        mockMvc.perform(put("/api/notifications/99/read"))
                .andExpect(status().isBadRequest());
    }
}
