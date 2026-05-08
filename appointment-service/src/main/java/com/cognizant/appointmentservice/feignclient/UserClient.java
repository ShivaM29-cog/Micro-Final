package com.cognizant.appointmentservice.feignclient;

import com.cognizant.appointmentservice.dto.DoctorSearchDTO;
import com.cognizant.appointmentservice.dto.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@FeignClient(name="USER-SERVICE")
public interface UserClient {

    @GetMapping("/users/internal/auth/{email}")
    User findUserByUsername(@PathVariable("email") String email);

    @GetMapping("/users/doctors/search")
    List<DoctorSearchDTO> findDoctorsBySpecialty(@RequestParam("specialty") String specialty);

    @GetMapping("/users/doctors")
    List<DoctorSearchDTO> findAllDoctors();

    @GetMapping("/users/{id}")
    User findUserById(@PathVariable("id") Integer id);
}

