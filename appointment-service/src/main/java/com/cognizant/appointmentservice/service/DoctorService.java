package com.cognizant.appointmentservice.service;

import com.cognizant.appointmentservice.feignclient.UserClient; // Import the bridge
import com.cognizant.appointmentservice.dto.DoctorSearchDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    // Inject the Feign Client instead of a Repository
    private final UserClient userClient;

    public List<DoctorSearchDTO> getDoctorsBySpecialty(String specialty) {
        return userClient.findDoctorsBySpecialty(specialty);
    }
}