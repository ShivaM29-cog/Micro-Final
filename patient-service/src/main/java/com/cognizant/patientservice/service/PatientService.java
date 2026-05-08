package com.cognizant.patientservice.service;

import com.cognizant.patientservice.dao.*;
import com.cognizant.patientservice.dto.*;
import com.cognizant.patientservice.entity.*;
import com.cognizant.patientservice.exception.*;
import com.cognizant.patientservice.feignclient.UserClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {
    private static final String DUPLICATE_REGISTRATION_MESSAGE =
            "This email/phone number already exists. Please try logging in instead.";

    private final PatientRepository patientRepo;
    private final PatientDocumentRepository docRepo;
    private final UserClient userClient;

    @Transactional
    public PatientResponse1 register(PatientRegisterRequest req, Integer userId) {
        // Check phone uniqueness in Patient table
        List<Patient> existingPatientsWithPhone = patientRepo.findByContactInfo(req.getContactInfo());
        if (!existingPatientsWithPhone.isEmpty()) {
            throw new BadRequestException(DUPLICATE_REGISTRATION_MESSAGE);
        }

        Patient patient = new Patient();
        patient.setUserID(userId);
        patient.setName(req.getName());
        patient.setDob(LocalDate.parse(req.getDob()));
        patient.setGender(req.getGender());
        patient.setAddress(req.getAddress());
        patient.setContactInfo(req.getContactInfo());
        patient.setStatus("Pending");
        Patient savedPatient = patientRepo.save(patient);
        log.info("Patient registered with ID: {} and status: Pending", savedPatient.getPatientID());
        return toResponse1(savedPatient);
    }



    @Transactional
    public DocumentResponse uploadDocument(DocumentUploadRequest req) {
        // Step 1: Validate patient exists
        Patient patient = resolvePatientId(req.getPatientID());
        req.setPatientID(patient.getPatientID());

        // Step 2: Validate document type - Only allow "idproof" or "health card"
        if (req.getDocType() == null || req.getDocType().trim().isEmpty()) {
            throw new BadRequestException("Document type is required");
        }

        String normalizedDocType = req.getDocType().trim().toLowerCase();
        if (!normalizedDocType.equals("idproof") && !normalizedDocType.equals("healthcard") && !normalizedDocType.equals("health card")) {
            throw new BadRequestException("Invalid document type. Allowed types are: IDProof, HealthCard");
        }

        // Step 3: Validate file URI is provided
        if (req.getFileURI() == null || req.getFileURI().trim().isEmpty()) {
            throw new BadRequestException("File URI is required");
        }

        // Step 4: Log the upload attempt
        log.info("Patient {} uploading document of type: {}", req.getPatientID(), req.getDocType());

        // Step 5: Create and save the document
        PatientDocument doc = new PatientDocument();
        doc.setPatientID(req.getPatientID());
        doc.setDocType(req.getDocType()); // Keep original case for storage
        doc.setFileURI(req.getFileURI());
        doc.setVerificationStatus("Pending");

        PatientDocument saved = docRepo.save(doc);

        // Step 6: Return the response
        return new DocumentResponse(
                saved.getDocumentID(),
                saved.getPatientID(),
                saved.getDocType(),
                saved.getFileURI(),
                saved.getUploadedDate(),
                saved.getVerificationStatus()
        );
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocuments(Integer patientId) {
        Patient patient = resolvePatientId(patientId);

        return docRepo.findByPatientID(patient.getPatientID()).stream()
                .map(this::toDocumentResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getAllDocuments() {
        return docRepo.findAll().stream()
                .map(this::toDocumentResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DocumentResponse updateDocumentStatus(Integer documentId, DocumentStatusRequest req) {
        PatientDocument document = docRepo.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + documentId));
        String status = normalizeDocumentStatus(req.getStatus());
        document.setVerificationStatus(status);
        return toDocumentResponse(docRepo.save(document));
    }



    @Transactional
    public PatientResponse updateProfile(Integer patientId, PatientUpdateRequest req) {
        Patient patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        // Profile update is ALLOWED for all patients (Pending, Active, Inactive)
        log.info("Patient {} updating profile", patientId);

        if (req.getAddress() != null) patient.setAddress(req.getAddress());
        if (req.getContactInfo() != null) {
            // CHANGE THIS VALIDATION BLOCK:
            List<Patient> existingPatients = patientRepo.findByContactInfo(req.getContactInfo());
            boolean phoneExistsForOtherPatient = existingPatients.stream()
                    .anyMatch(p -> !p.getPatientID().equals(patientId));

            if (phoneExistsForOtherPatient) {
                throw new BadRequestException("Contact information already exists for another patient");
            }

            patient.setContactInfo(req.getContactInfo());
        }


        Patient updatedPatient = patientRepo.save(patient);

        // Fetch email for the updated response
        String email = fetchEmailSafely(updatedPatient.getUserID());
        return toResponse(updatedPatient, email);
    }


    @Transactional
    public String updateStatus(Integer userId, UserStatusRequest req, Integer adminId) {
        Patient patient = patientRepo.findByUserID(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient record not found for user: " + userId));

        String oldStatus = patient.getStatus();
        patient.setStatus(req.getStatus());
        patientRepo.save(patient);

        log.info("Admin {} changed patient {} status from {} to {}", adminId, userId, oldStatus, req.getStatus());
        return "Status is changed to " + req.getStatus();
    }

    @Transactional
    public String updatePatientStatus(Integer patientId, UserStatusRequest req, Integer adminId) {
        Patient patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        String oldStatus = patient.getStatus();
        patient.setStatus(req.getStatus());
        patientRepo.save(patient);

        // Sync the status change back to User table
        try {
            userClient.updateUserStatus(patient.getUserID(), req, adminId);
            log.info("Admin {} changed patient {} status from {} to {}", adminId, patientId, oldStatus, req.getStatus());
        } catch (Exception e) {
            log.error("Failed to sync status to User table for patientId {}: {}", patientId, e.getMessage());
            throw new RuntimeException("Failed to sync status to User table", e);
        }

        return "Patient status changed to " + req.getStatus();
    }

    @Transactional(readOnly = true)
    public PatientResponse getPatientById(Integer patientId) {
        Patient patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        // Fetch the email from the User Microservice using the link (userID)
        String email = fetchEmailSafely(patient.getUserID());

        return toResponse(patient, email);
    }

    @Transactional(readOnly = true)
    public PatientResponse1 getUserById(Integer userId) {
        Patient patient = patientRepo.findByUserID(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient record not found for user: " + userId));

        return toResponse1(patient);
    }

    private Patient resolvePatientId(Integer patientOrUserId) {
        return patientRepo.findById(patientOrUserId)
                .or(() -> patientRepo.findByUserID(patientOrUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientOrUserId));
    }

    private String normalizeDocumentStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new BadRequestException("Document status is required");
        }
        String normalized = status.trim().toUpperCase();
        if (!List.of("PENDING", "APPROVED", "REJECTED").contains(normalized)) {
            throw new BadRequestException("Document status must be one of: PENDING, APPROVED, REJECTED");
        }
        return normalized;
    }

    // =========================================================
    // NEW METHODS: Get All Patients & Get Patients By Status
    // =========================================================

    @Transactional(readOnly = true)
    public List<PatientResponse1> getAllPatients() {
        log.info("Fetching all patients from the database");
        List<Patient> patients = patientRepo.findAll();

        return patients.stream()
                .map(this::toResponse1)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PatientResponse1> getPatientsByStatus(String status) {
        log.info("Fetching all patients with status: {}", status);
        List<Patient> patients = patientRepo.findAll();

        return patients.stream()
                .filter(p -> p.getStatus() != null && p.getStatus().equalsIgnoreCase(status))
                .map(this::toResponse1)
                .collect(Collectors.toList());
    }

    // =========================================================

    /**
     * Helper to bridge the gap between Patient DB and User DB
     */
    private String fetchEmailSafely(Integer userId) {
        try {
            User user = userClient.getUserById(userId);
            return (user != null) ? user.getEmail() : null;
        } catch (Exception e) {
            log.error("Failed to fetch email from User Service for userID {}: {}", userId, e.getMessage());
            return null;
        }
    }

    /**
     * Modified to accept email so SecurityService can verify ownership
     */
    private PatientResponse toResponse(Patient p, String email) {
        return new PatientResponse(
                p.getPatientID(),
                p.getUserID(),
                p.getName(),
                p.getDob(),
                p.getGender(),
                p.getAddress(),
                p.getContactInfo(),
                p.getStatus(),
                email // Now populated!
        );
    }

    private PatientResponse1 toResponse1(Patient p) {
        return new PatientResponse1(
                p.getPatientID(),
                p.getUserID(),
                p.getName(),
                p.getDob(),
                p.getGender(),
                p.getAddress(),
                p.getContactInfo(),
                p.getStatus()
        );
    }

    private DocumentResponse toDocumentResponse(PatientDocument doc) {
        return new DocumentResponse(
                doc.getDocumentID(),
                doc.getPatientID(),
                doc.getDocType(),
                doc.getFileURI(),
                doc.getUploadedDate(),
                doc.getVerificationStatus()
        );
    }
}
