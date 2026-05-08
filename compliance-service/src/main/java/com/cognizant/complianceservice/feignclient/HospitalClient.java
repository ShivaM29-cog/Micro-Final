package com.cognizant.complianceservice.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "HOSPITAL-SERVICE")
public interface HospitalClient {
    @GetMapping("/api/hospitals/{id}")
    Object getHospitalById(@PathVariable Integer id);
}
