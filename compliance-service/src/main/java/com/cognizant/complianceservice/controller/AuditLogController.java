package com.cognizant.complianceservice.controller;


import com.cognizant.complianceservice.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-log")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;
    @PostMapping("/{userId}/{action}/{resource}")
    public void log(@PathVariable("userId") Integer userId, @PathVariable("action") String action, @PathVariable("resource") String resource)

    {
        auditLogService.log(userId, action, resource);
    }
}

