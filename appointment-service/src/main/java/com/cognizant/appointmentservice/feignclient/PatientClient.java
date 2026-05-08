package com.cognizant.appointmentservice.feignclient;


import com.cognizant.appointmentservice.dto.PatientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PATIENT-SERVICE")
public interface PatientClient {
    @GetMapping("/api/patients/{patientId}")
    PatientResponse getPatientById(@PathVariable("patientId") Integer patientId);

    @GetMapping("/api/patients/user/{userId}")
    PatientResponse getPatientByUserId(@PathVariable("userId") Integer userId);
}
