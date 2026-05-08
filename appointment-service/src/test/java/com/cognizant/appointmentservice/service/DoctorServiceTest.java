package com.cognizant.appointmentservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.cognizant.appointmentservice.dto.DoctorSearchDTO;
import com.cognizant.appointmentservice.feignclient.UserClient;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private UserClient userClient;

    @InjectMocks
    private DoctorService doctorService;

    @Test
    void getDoctorsBySpecialtyDelegatesToFeignClient() {
        when(userClient.findDoctorsBySpecialty("Cardiology")).thenReturn(List.of(new DoctorSearchDTO(1, "Dr Rao", "Cardiology")));

        assertThat(doctorService.getDoctorsBySpecialty("Cardiology")).hasSize(1);
    }
}
