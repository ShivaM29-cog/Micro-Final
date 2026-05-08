
package com.cognizant.treatmentservice.controller;

import com.cognizant.treatmentservice.dto.*;
import com.cognizant.treatmentservice.service.TreatmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/treatments")
@RequiredArgsConstructor
public class TreatmentController {

    private final TreatmentService treatmentService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<TreatmentResponse> record(@Valid @RequestBody TreatmentRequest req) {
        return new ResponseEntity<>(treatmentService.record(req), HttpStatus.CREATED);
    }

    @GetMapping("/{patientId}/history")
    @PreAuthorize("hasRole('DOCTOR') or @securityService.isIdOwner(#patientId)")
    public ResponseEntity<MedicalHistoryDTO> getHistory(@PathVariable Integer patientId) {
        return ResponseEntity.ok(treatmentService.buildHistory(patientId));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasRole('DOCTOR') or @securityService.isIdOwner(#patientId)")
    public ResponseEntity<List<TreatmentResponse>> getByPatient(@PathVariable Integer patientId) {
        return ResponseEntity.ok(treatmentService.getByPatient(patientId));
    }
    @PutMapping("/patients/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<TreatmentResponse> updatePatient(
            @PathVariable Integer id,
            @Valid @RequestBody PatientUpdateRequest req) {
        return ResponseEntity.ok(treatmentService.updatePatientRecord(id, req));
    }



    @GetMapping("/{id}")
    @PreAuthorize("!hasRole('PATIENT') and !hasRole('PROGRAM_MANAGER')")
    public ResponseEntity<TreatmentResponse> getByTreatmentId(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(treatmentService.getById(id));
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'HOSPITAL_ADMINISTRATOR', 'ADMIN', 'PROGRAM_MANAGER')")
    public ResponseEntity<List<TreatmentResponse>> getAllTreatments() {
        return ResponseEntity.ok(treatmentService.getAll());
    }
}
