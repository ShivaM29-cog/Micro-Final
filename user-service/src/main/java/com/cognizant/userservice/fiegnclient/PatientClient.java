package com.cognizant.userservice.fiegnclient;

import com.cognizant.userservice.dto.DocumentUploadRequest;
import com.cognizant.userservice.dto.DocumentResponse;
import com.cognizant.userservice.dto.PatientRegisterRequest;
import com.cognizant.userservice.dto.PatientResponse;
import com.cognizant.userservice.dto.PatientUpdateRequest;
import com.cognizant.userservice.dto.UserResponse;
import com.cognizant.userservice.dto.UserStatusRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "PATIENT-SERVICE")
public interface PatientClient {
    @PostMapping("/api/patients/register/{userId}")
    PatientResponse register(@Valid @RequestBody PatientRegisterRequest req,@PathVariable Integer userId);

    @PutMapping("/api/patients/{userId}/status")
    String updateStatus(@PathVariable("userId") Integer userId, @RequestBody UserStatusRequest req, @RequestParam("adminId") Integer adminId);

    @PostMapping("/api/patients/documents")
    DocumentResponse uploadDocument(@RequestBody DocumentUploadRequest req);

    @PutMapping("/api/patients/{patientId}")
    PatientResponse updateProfile(@PathVariable Integer patientId, @RequestBody PatientUpdateRequest req);
}
