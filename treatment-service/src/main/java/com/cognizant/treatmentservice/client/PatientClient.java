package com.cognizant.treatmentservice.client;

import com.cognizant.treatmentservice.dto.MedicalHistoryDTO;
import com.cognizant.treatmentservice.dto.MedicalSummaryDTO;
import com.cognizant.treatmentservice.config.FeignClientConfig; // Import your new config
import com.cognizant.treatmentservice.dto.PatientDTO;
import com.cognizant.treatmentservice.dto.PatientResponse;
import com.cognizant.treatmentservice.dto.PatientUpdateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Added the configuration attribute to link your JWT interceptor
@FeignClient(name = "patient-service", url = "http://localhost:9082", configuration = FeignClientConfig.class)
public interface PatientClient {

    @GetMapping("/api/patients/{id}")
    PatientDTO getPatientById(@PathVariable("id") Integer id);

    @PutMapping("/api/patients/{id}")
    PatientResponse updatePatient(@PathVariable("id") Integer id, @RequestBody PatientUpdateRequest req);

    @GetMapping("/api/patients")
    List<PatientDTO> getAllPatients(@RequestParam(value = "status", required = false) String status);
    // Add these two:
//    @GetMapping("/api/patients/{id}/history")
//    MedicalHistoryDTO getHistory(@PathVariable("id") Integer id);
//
//    @GetMapping("/api/patients/{id}/summary")
//    MedicalSummaryDTO getSummary(@PathVariable("id") Integer id);

}
