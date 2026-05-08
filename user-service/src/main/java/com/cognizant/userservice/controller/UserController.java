package com.cognizant.userservice.controller;

import com.cognizant.userservice.dto.*;
import com.cognizant.userservice.entity.Doctor;
import com.cognizant.userservice.entity.User;
import com.cognizant.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<PatientResponse> register(@Valid @RequestBody PatientRegisterRequest req) {
        return new ResponseEntity<>(userService.register(req), HttpStatus.CREATED);
    }

    // INTERNAL USE ONLY: Used by backend services for authentication.
    @GetMapping("/internal/auth/{email}")
    public AuthUserResponse findAuthUserByUsername(@PathVariable("email") String email)
    {
        return userService.findAuthUserByUsername(email);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getUsers(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(userService.getUsers(status));
    }

    // =====================================================================
    // NEW: Unified Dynamic Search Endpoint (Uses Query Params)
    // =====================================================================
    @GetMapping("/filter")
    public ResponseEntity<List<UserResponse>> filterUsers(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String role) {
        return ResponseEntity.ok(userService.filterUsers(id, email, status, role));
    }
    // =====================================================================

    @PutMapping("/{userId}/status")
    public ResponseEntity<UserResponse> updateStatus(
            @PathVariable Integer userId,
            @Valid @RequestBody UserStatusRequest req,
            @RequestParam Integer adminId) {
        return ResponseEntity.ok(userService.updateStatus(userId, req, adminId));
    }

    @PostMapping("/documents")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @Valid @RequestBody DocumentUploadRequest req) {
        return new ResponseEntity<>(userService.uploadDocument(req), HttpStatus.CREATED);
    }


    @PutMapping("/{userId}/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileResponse> updateUserProfile(
            @PathVariable Integer userId,
            @Valid @RequestBody UserProfileUpdateRequest req) {
        return ResponseEntity.ok(userService.updateUserProfile(userId, req));
    }

    // Returns safe UserResponse DTO without password
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(userService.getUserResponseById(id));
    }

    // Safe endpoint to search a user by email without leaking password
    @GetMapping("/search/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable("email") String email) {
        return ResponseEntity.ok(userService.getUserResponseByEmail(email));
    }

    @GetMapping("/doctors/search")
    public ResponseEntity<List<DoctorSearchDTO>> getDoctorsBySpecialty(@RequestParam String specialty) {
        List<Doctor> doctors = userService.findDoctorsBySpecialization(specialty);

        List<DoctorSearchDTO> safeDoctors = doctors.stream()
                .map(d -> new DoctorSearchDTO(
                        d.getUser().getUserID(),
                        d.getUser().getName(),
                        d.getSpecialization()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(safeDoctors);
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorSearchDTO>> getAllDoctors() {
        return ResponseEntity.ok(userService.findAllDoctors());
    }
}
