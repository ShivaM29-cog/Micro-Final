package com.cognizant.userservice.fiegnclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name="COMPLIANCE-SERVICE")
public interface AuditLogClient {
    @PostMapping("/api/audit-log/{userId}/{action}/{resource}")
     void log(@PathVariable("userId") Integer userId, @PathVariable("action") String action, @PathVariable("resource") String resource);
}
