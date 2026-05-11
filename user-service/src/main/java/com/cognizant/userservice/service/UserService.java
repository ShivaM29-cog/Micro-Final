package com.cognizant.userservice.service;

import com.cognizant.userservice.dao.UserRepository;
import com.cognizant.userservice.dao.DoctorRepository;
import com.cognizant.userservice.dto.*;
import com.cognizant.userservice.entity.Doctor;
import com.cognizant.userservice.entity.User;
import com.cognizant.userservice.exception.AppException;
import com.cognizant.userservice.exception.BadRequestException;
import com.cognizant.userservice.exception.ResourceNotFoundException;
import com.cognizant.userservice.fiegnclient.PatientClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientClient patientClient;
    private final PasswordEncoder passwordEncoder;

    private static final Set<String> VALID_STATUSES = Set.of("APPROVED", "PENDING", "REJECTED");
    private static final String DUPLICATE_REGISTRATION_MESSAGE =
            "This email/phone number already exists. Please try logging in instead.";

    public User findUserByUsername(String email)
    {
        User user=userRepository.findByEmail(email);
        if(user==null)
            throw new ResourceNotFoundException("User Not found with the email");
        return user;
    }

    @Transactional(readOnly = true)
    public AuthUserResponse findAuthUserByUsername(String email) {
        User user = findUserByUsername(email);
        return new AuthUserResponse(
                user.getUserID(),
                user.getName(),
                user.getRole(),
                user.getEmail(),
                user.getPassword()
        );
    }

    @Transactional(readOnly = true)
    public User findById(Integer id) {
        log.info("Fetching user by id={}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("User with ID '%d' could not be found.", id)));
    }

    @Transactional(readOnly = true)
    public UserResponse getUserResponseById(Integer id) {
        User user = findById(id);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserResponseByEmail(String email) {
        User user = findUserByUsername(email);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(String status) {
        log.info("Fetching users status={}", status);
        List<User> users = userRepository.findAll();
        if (status != null && !status.isBlank()) {
            String normalizedStatus = canonicalStatus(status);
            users = users.stream()
                    .filter(u -> u.getStatus() != null && canonicalStatus(u.getStatus()).equals(normalizedStatus))
                    .collect(Collectors.toList());
        }
        return users.stream().map(this::toResponse).collect(Collectors.toList());
    }

    // =====================================================================
    // NEW: Dynamic Filter Method
    // =====================================================================
    @Transactional(readOnly = true)
    public List<UserResponse> filterUsers(Integer id, String email, String status, String role) {
        log.info("Filtering users with params: id={}, email={}, status={}, role={}", id, email, status, role);
        List<User> allUsers = userRepository.findAll();

        return allUsers.stream()
                .filter(u -> id == null || u.getUserID().equals(id))
                .filter(u -> email == null || u.getEmail().equalsIgnoreCase(email))
                .filter(u -> status == null || canonicalStatus(u.getStatus()).equals(canonicalStatus(status)))
                .filter(u -> role == null || u.getRole().equalsIgnoreCase(role))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    // =====================================================================

    @Transactional
    public UserResponse updateStatus(Integer userId, UserStatusRequest req, Integer adminId) {
        log.info("Admin {} updating status of userId={} to {}", adminId, userId, req.getStatus());
        String status = req.getStatus().trim().toUpperCase();
        if (!VALID_STATUSES.contains(status)) {
            throw new BadRequestException("Invalid status. Allowed: APPROVED, PENDING, REJECTED");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));
        if(user.getRole().equals("PATIENT")) {
            req.setStatus(status);
            user.setStatus(status);
            patientClient.updateStatus(userId, req, adminId);
        } else {
            user.setStatus(status);
        }
        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    public DocumentResponse uploadDocument(DocumentUploadRequest req) {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // 2. Fetch the user details from the database
        User loggedInUser = userRepository.findByEmail(currentEmail);

        if (loggedInUser != null) {
            // 3. Ensure ONLY patients can upload documents
            if (!loggedInUser.getRole().equalsIgnoreCase("PATIENT")) {
                throw new AppException("Only logged-in patients can upload documents.", HttpStatus.FORBIDDEN);
            }

            // 4. Ensure the patient is not uploading for someone else
            if (!loggedInUser.getUserID().equals(req.getPatientID())) {
                throw new AppException("you are trying to upload document for the other patient", HttpStatus.FORBIDDEN);
            }
        }
        try {
            return patientClient.uploadDocument(req);
        } catch (feign.FeignException.BadRequest e) {
            // Handle 400 Bad Request from PatientService
            String errorMessage = extractErrorMessage(e.contentUTF8());
            throw new BadRequestException(errorMessage);
        } catch (feign.FeignException e) {
            // Handle other Feign exceptions
            String errorMessage = extractErrorMessage(e.contentUTF8());
            if (errorMessage != null && !errorMessage.isEmpty()) {
                throw new BadRequestException(errorMessage);
            }
            throw new BadRequestException("Error uploading document");
        } catch (Exception e) {
            throw new BadRequestException("Error uploading document: " + e.getMessage());
        }
    }

    private String extractErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.isEmpty()) {
            return "Invalid request";
        }

        try {
            // Extract message from JSON response
            if (responseBody.contains("\"message\":\"")) {
                int startIndex = responseBody.indexOf("\"message\":\"") + 11;
                int endIndex = responseBody.indexOf("\"", startIndex);
                if (startIndex > 10 && endIndex > startIndex) {
                    return responseBody.substring(startIndex, endIndex);
                }
            }
        } catch (Exception e) {
            log.error("Error extracting error message: {}", e.getMessage());
        }

        return responseBody;
    }


    @Transactional
    public UserProfileResponse updateUserProfile(Integer userId, UserProfileUpdateRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!user.getEmail().equalsIgnoreCase(currentEmail)) {
            throw new BadRequestException("You can only update your own profile");
        }

        if (req.getName() != null && !req.getName().isBlank()) user.setName(req.getName());
        if (req.getEmail() != null && !req.getEmail().isBlank() && !req.getEmail().equalsIgnoreCase(user.getEmail())) {
            User existingUser = userRepository.findByEmail(req.getEmail());
            if (existingUser != null && !existingUser.getUserID().equals(userId)) {
                throw new BadRequestException("Email already exists for another user");
            }
            user.setEmail(req.getEmail());
        }
        if (req.getAddress() != null) user.setAddress(req.getAddress());
        if (req.getContactInfo() !=


                null) {
            // CHANGE THIS VALIDATION BLOCK:
            List<User> existingUsers = userRepository.findByPhone(req.getContactInfo());
            boolean phoneExistsForOtherUser = existingUsers.stream()
                    .anyMatch(u -> !u.getUserID().equals(userId));

            if (phoneExistsForOtherUser) {
                throw new BadRequestException("Phone number already exists for another user");
            }

            user.setContactInfo(req.getContactInfo());
            user.setPhone(req.getContactInfo());
        }

        User updatedUser = userRepository.save(user);

        try {
            PatientUpdateRequest patientReq = new PatientUpdateRequest(req.getAddress(), req.getContactInfo());
            patientClient.updateProfile(userId, patientReq);
        } catch (Exception e) {
            log.error("CRITICAL: Sync failed for Patient {}. Data is now inconsistent. Error: {}", userId, e.getMessage());
        }

        return new UserProfileResponse(updatedUser);
    }


    private UserResponse toResponse(User u) {
        return new UserResponse(u.getUserID(), u.getName(), u.getRole(),
                u.getEmail(), u.getPhone(), u.getStatus(), u.getAddress(), u.getContactInfo());
    }

    private String canonicalStatus(String status) {
        if (status == null) {
            return "";
        }
        return switch (status.trim().toUpperCase()) {
            case "ACTIVE" -> "APPROVED";
            case "INACTIVE", "SUSPENDED" -> "REJECTED";
            default -> status.trim().toUpperCase();
        };
    }

    public PatientResponse register(PatientRegisterRequest req) {
        // Check both email and phone existence first
        boolean emailExists = userRepository.findByEmail(req.getEmail()) != null;
        boolean phoneExists = !userRepository.findByPhone(req.getContactInfo()).isEmpty();

        if (emailExists || phoneExists) {
            System.out.println(userRepository.findByEmail(req.getEmail()));
            System.out.println(!userRepository.findByPhone(req.getContactInfo()).isEmpty());

            throw new BadRequestException(DUPLICATE_REGISTRATION_MESSAGE);
        }

        // If we reach here, both email and phone are unique
        User user = new User();
        user.setName(req.getName());
        user.setRole("PATIENT");
        user.setEmail(req.getEmail());
        user.setPhone(req.getContactInfo());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setStatus("PENDING");
        User savedUser = userRepository.save(user);

        return patientClient.register(req, savedUser.getUserID());
    }



    public List<Doctor> findDoctorsBySpecialization(String specialization) {
        List<Doctor> doctors = doctorRepository.findBySpecializationIgnoreCase(specialization);
        if (doctors.isEmpty()) {
            throw new RuntimeException("No doctors found with specialty: " + specialization);
        }
        return doctors;
    }

    public List<DoctorSearchDTO> findAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(d -> new DoctorSearchDTO(
                        d.getUser().getUserID(),
                        d.getUser().getName(),
                        d.getSpecialization()
                ))
                .collect(Collectors.toList());
    }
}
