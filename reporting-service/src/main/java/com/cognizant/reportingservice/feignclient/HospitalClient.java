package com.cognizant.reportingservice.feignclient;

import com.cognizant.reportingservice.dto.HospitalDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "HOSPITAL-SERVICE")
public interface HospitalClient {

    @GetMapping("/api/hospitals")
    List<HospitalDTO> getAllHospitals();
}
