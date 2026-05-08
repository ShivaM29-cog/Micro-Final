package com.cognizant.complianceservice.controller;

import com.cognizant.complianceservice.dto.AuditLogResponse;
import com.cognizant.complianceservice.dto.ComplianceRequest;
import com.cognizant.complianceservice.dto.ComplianceResponse;
import com.cognizant.complianceservice.service.ComplianceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ComplianceService complianceService;

    /** COMP-001 – Create compliance record */
    @PostMapping
    public ResponseEntity<ComplianceResponse> create(
            @Valid @RequestBody ComplianceRequest req,
            @RequestParam Integer officerId) {
        log.info("POST /api/compliance officerId={}", officerId);
        return new ResponseEntity<>(complianceService.create(req, officerId), HttpStatus.CREATED);
    }

    /** COMP-001 – Update compliance record */
    @PutMapping("/{id}")
    public ResponseEntity<ComplianceResponse> update(
            @PathVariable Integer id,
            @Valid @RequestBody ComplianceRequest req,
            @RequestParam Integer officerId) {
        return ResponseEntity.ok(complianceService.update(id, req, officerId));
    }

    /** COMP-002 – Search and filter compliance records */
    @GetMapping
    public ResponseEntity<List<ComplianceResponse>> search(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) Integer entityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(complianceService.search(type, result, entityId, startDate, endDate));
    }

    /** COMP-003 – View audit logs (read-only) */
    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogs() {
        log.info("GET /api/compliance/audit-logs");
        return ResponseEntity.ok(complianceService.getAuditLogs());
    }
}