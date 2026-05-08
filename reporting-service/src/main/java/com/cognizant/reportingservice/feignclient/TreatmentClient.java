package com.cognizant.reportingservice.feignclient;

import com.cognizant.reportingservice.dto.TreatmentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "TREATMENT-SERVICE")
public interface TreatmentClient {
    @GetMapping("/api/treatments")
    List<TreatmentDTO> getAllTreatments();
}
