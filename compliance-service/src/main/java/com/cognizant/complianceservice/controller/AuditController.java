package com.cognizant.complianceservice.controller;

import com.cognizant.complianceservice.dto.AuditRequest;
import com.cognizant.complianceservice.dto.AuditResponse;
import com.cognizant.complianceservice.service.AuditService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/audits")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    /** AUDT-001 – Create audit (default status: Scheduled) */
    @PostMapping
    public ResponseEntity<AuditResponse> create(@Valid @RequestBody AuditRequest req) {
        log.info("POST /api/audits officerId={}", req.getOfficerId());
        return new ResponseEntity<>(auditService.create(req), HttpStatus.CREATED);
    }

    /** AUDT-001 – Update findings / status (Scheduled→In-Progress→Completed) */
    @PutMapping("/{auditId}")
    public ResponseEntity<AuditResponse> update(
            @PathVariable Integer auditId,
            @Valid @RequestBody AuditRequest req,
            @RequestParam Integer requesterId) {
        return ResponseEntity.ok(auditService.update(auditId, req, requesterId));
    }

    /** AUDT-002 – Dashboard: list all audits, optional ?status= filter */
    @GetMapping
    public ResponseEntity<List<AuditResponse>> getAll(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(auditService.getAll(status));
    }

    /** AUDT-002 – View full details of a single audit */
    @GetMapping("/{auditId}")
    public ResponseEntity<AuditResponse> getById(@PathVariable Integer auditId) {
        return ResponseEntity.ok(auditService.getById(auditId));
    }
}