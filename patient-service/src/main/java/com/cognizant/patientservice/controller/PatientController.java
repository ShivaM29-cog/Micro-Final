package com.cognizant.patientservice.controller;

import com.cognizant.patientservice.dto.*;
import com.cognizant.patientservice.entity.Patient;
import com.cognizant.patientservice.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/register/{userId}")
    public PatientResponse1 register(@Valid @RequestBody PatientRegisterRequest req, @PathVariable Integer userId) {
        return patientService.register(req, userId);
    }

    @PostMapping("/documents")
    public ResponseEntity<DocumentResponse> uploadDocument(@Valid @RequestBody DocumentUploadRequest req) {
        return new ResponseEntity<>(patientService.uploadDocument(req), HttpStatus.CREATED);
    }

    @GetMapping("/{patientId}/documents")
    public ResponseEntity<List<DocumentResponse>> getDocuments(@PathVariable Integer patientId) {
        return ResponseEntity.ok(patientService.getDocuments(patientId));
    }

    @GetMapping("/documents/all")
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {
        return ResponseEntity.ok(patientService.getAllDocuments());
    }

    @PutMapping("/documents/{documentId}/status")
    public ResponseEntity<DocumentResponse> updateDocumentStatus(
            @PathVariable Integer documentId,
            @Valid @RequestBody DocumentStatusRequest req) {
        return ResponseEntity.ok(patientService.updateDocumentStatus(documentId, req));
    }

    @PutMapping("/{patientId}")
    public ResponseEntity<PatientResponse> updateProfile(
            @PathVariable Integer patientId,
            @Valid @RequestBody PatientUpdateRequest req) {

        PatientResponse response = patientService.updateProfile(patientId, req);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{userId}/status")
    public String updateStatus(
            @PathVariable Integer userId,
            @Valid @RequestBody UserStatusRequest req,
            @RequestParam Integer adminId) {
        // This calls the local service to update the Patient table
        return patientService.updateStatus(userId, req, adminId);
    }

    // Retained from Version 1
    @PutMapping("/status/{patientId}")
    public ResponseEntity<String> updatePatientStatus(
            @PathVariable Integer patientId,
            @Valid @RequestBody UserStatusRequest req,
            @RequestParam Integer adminId) {
        return ResponseEntity.ok(patientService.updatePatientStatus(patientId, req, adminId));
    }

    // Path updated to avoid ambiguous mapping with getPatientById
    @GetMapping("/user/{userId}")
    public PatientResponse1 getUserById(@PathVariable Integer userId) {
        return patientService.getUserById(userId);
    }

    // ==============ADDITIONAL ADDED BY GOWTHAMAN======================

    @GetMapping("/{patientId}")
    public PatientResponse getPatientById(@PathVariable Integer patientId) {
        return patientService.getPatientById(patientId);
    }

    // =========================================================
    // NEW ENDPOINTS: Get All Patients & Get Patients By Status
    // =========================================================

    @GetMapping
    public ResponseEntity<List<PatientResponse1>> getAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @GetMapping("/search")
    public ResponseEntity<List<PatientResponse1>> getPatientsByStatus(@RequestParam String status) {
        return ResponseEntity.ok(patientService.getPatientsByStatus(status));
    }
}
