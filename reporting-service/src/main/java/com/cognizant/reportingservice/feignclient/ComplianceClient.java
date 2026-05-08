package com.cognizant.reportingservice.feignclient;

import com.cognizant.reportingservice.dto.ComplianceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "COMPLIANCE-SERVICE")
public interface ComplianceClient {

    @GetMapping("/api/compliance")
    List<ComplianceDTO> getAllCompliance();
}
