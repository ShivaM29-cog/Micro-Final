package com.cognizant.complianceservice.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "TREATMENT-SERVICE")
public interface TreatmentClient {
    @GetMapping("/api/treatments/{id}")
    Object getTreatmentById(@PathVariable Integer id);
}
