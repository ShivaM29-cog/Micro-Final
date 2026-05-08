package com.cognizant.treatmentservice.service;

import com.cognizant.treatmentservice.client.*;
import com.cognizant.treatmentservice.dao.*;
import com.cognizant.treatmentservice.dto.*;
import com.cognizant.treatmentservice.entity.*;
import com.cognizant.treatmentservice.exception.*;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TreatmentService {

    private final TreatmentRepository treatmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientClient patientClient;
    private final UserClient userClient;

    /**
     * STICKY SECURITY: Used for creating new records.
     * Only a valid DOCTOR can record a treatment.
     */
    @Transactional
    public TreatmentResponse record(TreatmentRequest req) {
        // 1. Validate inputs
        if (req == null || isBlank(req.getDiagnosis()) || isBlank(req.getPrescription())) {
            throw new ExternalServiceException("Diagnosis and Prescription are mandatory.", 400);
        }

        // 2. Get email from the JWT (the "sub" field we just decoded)
        String doctorEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // 3. Fetch the Doctor's ID using that email
        // You NEED this call because the ID 101, 102, etc., isn't in your token!
        UserDTO doctor;
        try {
            doctor = userClient.getUserByEmail(doctorEmail); // Add this one method to UserClient
            if (doctor == null) throw new ResourceNotFoundException("Doctor profile not found.");
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to identify logged-in doctor: " + e.getMessage(), 500);
        }

        // 4. Validate Patient
        PatientDTO patient = getPatientSafely(req.getPatientId());

        // 5. Create Treatment record
        Treatment t = new Treatment();
        t.setPatientId(req.getPatientId());
        t.setDoctorId(doctor.getUserID()); // Use ID from the fetched doctor object
        t.setDiagnosis(req.getDiagnosis().trim());
        t.setPrescription(req.getPrescription().trim());
        t.setStatus(req.getStatus().trim());

        Treatment saved = treatmentRepository.save(t);

        // 6. Update Medical Record Summary
        updateMedicalRecord(req.getPatientId(), saved.getStatus());

        return toResponse(saved, patient.getName(), doctor.getName());
    }

    private void updateMedicalRecord(Integer patientId, String status) {
        try {
            MedicalRecord record = medicalRecordRepository.findByPatientId(patientId)
                    .orElse(new MedicalRecord());
            record.setPatientId(patientId);
            record.setStatus(status);
            medicalRecordRepository.save(record);
        } catch (Exception e) {
            log.warn("MedicalRecord sync failed: {}", e.getMessage());
        }
    }

    /**
     * RELAXED HELPER: Used for viewing data.
     * Does not care if the user is a Doctor or Admin, just gets the name.
     */
    private String getDoctorNameOnly(Integer id) {
        try {
            UserDTO dto = userClient.getUserById(id);
            return (dto != null) ? dto.getName() : "Unknown Staff";
        } catch (Exception e) {
            log.warn("Could not fetch name for User ID: {}. Falling back to dummy.", id);
            return "Medical Staff";
        }
    }

    @Transactional(readOnly = true)
    public List<TreatmentResponse> getByPatient(Integer patientId) {
        PatientDTO patient = getPatientSafely(patientId);
        return treatmentRepository.findByPatientId(patientId).stream()
                .map(t -> toResponse(t, patient.getName(), getDoctorNameOnly(t.getDoctorId())))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MedicalHistoryDTO buildHistory(Integer patientId) {
        // 1. Fetch the patient first (this gets the name)
        PatientDTO patient = getPatientSafely(patientId);

        // 2. Map the entities to your new TreatmentHistoryDTO
        List<TreatmentHistoryDTO> simplifiedTreatments = treatmentRepository.findByPatientId(patientId).stream()
                .map(t -> new TreatmentHistoryDTO(
                        t.getTreatmentID(),
                        getDoctorNameOnly(t.getDoctorId()), // Get doctor name from UserClient
                        t.getDiagnosis(),
                        t.getPrescription(),
                        t.getStatus(),
                        t.getDate()
                ))
                .collect(Collectors.toList());

        // 3. Explicitly pass the name and the list to the constructor
        // Make sure patient.getName() is not null here!
        return new MedicalHistoryDTO(patient.getName(), simplifiedTreatments);
    }

    @Transactional(readOnly = true)
    public MedicalSummaryDTO buildSummary(Integer patientId) {
        getPatientSafely(patientId);
        return new MedicalSummaryDTO(patientId, "Summary for patient " + patientId);
    }

    @Transactional
    public TreatmentResponse updatePatientRecord(Integer treatmentId, PatientUpdateRequest req) {
        // 1. Find the existing treatment
        Treatment treatment = treatmentRepository.findById(treatmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Treatment not found with ID: " + treatmentId));

        // 2. Security Check: Only the doctor who created the record can update it
        String authenticatedEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // Fetch doctor details by the email from JWT to get their ID
        UserDTO currentUser = userClient.getUserByEmail(authenticatedEmail);

        if (!treatment.getDoctorId().equals(currentUser.getUserID())) {
            throw new ExternalServiceException("Denied: You can only edit your own treatment records.", 403);
        }

        // 3. Update only the provided fields
        if (req.getDiagnosis() != null && !req.getDiagnosis().isBlank()) {
            treatment.setDiagnosis(req.getDiagnosis().trim());
        }

        if (req.getPrescription() != null && !req.getPrescription().isBlank()) {
            treatment.setPrescription(req.getPrescription().trim());
        }

        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            treatment.setStatus(req.getStatus().trim());
            // Sync the status to the MedicalRecord summary
            updateMedicalRecord(treatment.getPatientId(), treatment.getStatus());
        }

        // 4. Save and Return
        Treatment saved = treatmentRepository.save(treatment);

        // Get patient and doctor names for the response
        PatientDTO patient = getPatientSafely(saved.getPatientId());

        return toResponse(saved, patient.getName(), currentUser.getName());
    }

    // --- RECOVERY HELPERS ---

    private PatientDTO getPatientSafely(Integer id) {
        try {
            PatientDTO dto = patientClient.getPatientById(id);
            if (dto == null) throw new ResourceNotFoundException("Patient not found");
            return dto;
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Patient with ID " + id + " does not exist.");
        } catch (Exception e) {
            log.error("Patient Service down for ID {}: {}", id, e.getMessage());
            PatientDTO dummy = new PatientDTO();
            dummy.setName("Unknown Patient");
            return dummy;
        }
    }

    private UserDTO getUserSafely(Integer id) {
        try {
            UserDTO dto = userClient.getUserById(id);
            if (dto == null) {
                throw new ResourceNotFoundException("User with ID " + id + " not found.");
            }
            // THE STRICT CHECK: This is why history was failing
            if (!"DOCTOR".equalsIgnoreCase(dto.getRole())) {
                throw new ExternalServiceException("User with ID " + id + " is not a Doctor.", 400);
            }
            return dto;
        } catch (ExternalServiceException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("User Service down for ID {}: {}", id, e.getMessage());
            UserDTO dummy = new UserDTO();
            dummy.setUserID(id);
            dummy.setName("Medical Staff");
            dummy.setRole("DOCTOR");
            dummy.setEmail("");
            return dummy;
        }
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    private TreatmentResponse toResponse(Treatment t, String pName, String dName) {
        return new TreatmentResponse(
                t.getTreatmentID() != null ? t.getTreatmentID() : 0,
                t.getPatientId(),
                t.getDoctorId(),
                pName,
                dName,
                t.getDiagnosis(),
                t.getPrescription(),
                t.getStatus(),
                t.getDate()
        );
    }




    @Transactional(readOnly = true)
    public TreatmentResponse getById(Integer id) {
        // 1. Fetch the treatment or throw 404
        Treatment t = treatmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Treatment record not found with ID: " + id));

        // 2. Fetch the Patient info to get the name for the response
        PatientDTO patient = getPatientSafely(t.getPatientId());

        // 3. Fetch the Doctor name using your existing helper
        String doctorName = getDoctorNameOnly(t.getDoctorId());

        // 4. Return the fully populated response
        return toResponse(t, patient.getName(), doctorName);
    }
    @Transactional(readOnly = true)
    public List<TreatmentResponse> getAll() {
        // 1. Fetch all treatment entities
        List<Treatment> treatments = treatmentRepository.findAll();

        Map<Integer, String> patientNames = fetchPatientNamesById();
        Map<Integer, String> doctorNames = fetchDoctorNamesById();

        // 2. Map them to Response DTOs
        return treatments.stream().map(t -> {
            String patientName = patientNames.get(t.getPatientId());
            if (patientName == null) {
                patientName = getPatientSafely(t.getPatientId()).getName();
            }

            String doctorName = doctorNames.get(t.getDoctorId());
            if (doctorName == null) {
                doctorName = getDoctorNameOnly(t.getDoctorId());
            }

            // Use your existing toResponse helper
            return toResponse(t, patientName, doctorName);
        }).collect(Collectors.toList());
    }

    private Map<Integer, String> fetchPatientNamesById() {
        try {
            return patientClient.getAllPatients(null).stream()
                    .collect(Collectors.toMap(PatientDTO::getPatientID, PatientDTO::getName, (first, ignored) -> first));
        } catch (Exception e) {
            log.warn("Bulk patient lookup failed, falling back to per-patient lookups: {}", e.getMessage());
            return Map.of();
        }
    }

    private Map<Integer, String> fetchDoctorNamesById() {
        try {
            return userClient.getAllUsers(null).stream()
                    .filter(u -> "DOCTOR".equalsIgnoreCase(u.getRole()))
                    .collect(Collectors.toMap(UserDTO::getUserID, UserDTO::getName, (first, ignored) -> first));
        } catch (Exception e) {
            log.warn("Bulk user lookup failed, falling back to per-doctor lookups: {}", e.getMessage());
            return Map.of();
        }
    }
}
