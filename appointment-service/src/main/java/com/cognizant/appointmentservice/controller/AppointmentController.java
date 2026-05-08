package com.cognizant.appointmentservice.controller;

import com.cognizant.appointmentservice.dto.*;
import com.cognizant.appointmentservice.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // --- DOCTOR ENDPOINTS ---

    @PostMapping("/availability")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<String> setAvailability(@Valid @RequestBody AvailabilityRequest request, Principal principal) {
        appointmentService.setAvailability(
                request.getDoctorid(),
                request.getDate(),
                request.getSlotPeriod(),
                principal.getName()
        );
        return new ResponseEntity<>("Hourly slots created successfully", HttpStatus.CREATED);
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsByDoctor(@PathVariable Integer doctorId, Principal principal) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByDoctor(doctorId, principal.getName()));
    }

    @GetMapping("/schedule/doctor/{doctorId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<ScheduleResponseDTO>> getSchedulesByDoctor(@PathVariable Integer doctorId, Principal principal) {
        return ResponseEntity.ok(appointmentService.getSchedulesByDoctor(doctorId, principal.getName()));
    }

    // --- PATIENT ENDPOINTS ---

    @PostMapping("/book")
    public ResponseEntity<AppointmentDTO> bookAppointment(@Valid @RequestBody BookingRequest request, Principal principal) {
        return new ResponseEntity<>(
                appointmentService.bookAppointmentForPatient(
                        request.getScheduleid(),
                        request.getRequestedTime(),
                        principal.getName()
                ),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/slots/{doctorId}")
    public ResponseEntity<List<SlotResponseDTO>> getAvailableSlots(
            @PathVariable Integer doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(appointmentService.getAvailableSlots(doctorId, date));
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorSearchDTO>> getDoctorsBySpecialty(@RequestParam String specialty) {
        return ResponseEntity.ok(appointmentService.getDoctorsBySpecialty(specialty));
    }

    @GetMapping("/doctors/all")
    public ResponseEntity<List<DoctorSearchDTO>> getAllDoctors() {
        return ResponseEntity.ok(appointmentService.getAllDoctors());
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsByPatient(@PathVariable Integer patientId, Principal principal) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByPatient(patientId, principal.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'HOSPITAL_ADMINISTRATOR', 'ADMIN', 'PROGRAM_MANAGER', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<AppointmentDTO> getAppointmentById(@PathVariable Integer id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    // --- SHARED/HOSPITAL_ADMINISTRATOR ENDPOINTS ---

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMINISTRATOR', 'ADMIN', 'PROGRAM_MANAGER')")
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @PutMapping("/checkin/{id}")
    public ResponseEntity<String> checkInPatient(@PathVariable Integer id) {
        appointmentService.checkInPatient(id);
        return ResponseEntity.ok("Patient checked in");
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMINISTRATOR', 'ADMIN', 'DOCTOR')")
    public ResponseEntity<String> confirmAppointment(@PathVariable Integer id, Principal principal) {
        boolean isDoctor = principal instanceof org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                && ((org.springframework.security.authentication.UsernamePasswordAuthenticationToken) principal)
                .getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));

        if (isDoctor) {
            appointmentService.confirmAppointmentByDoctor(id, principal.getName());
        } else {
            appointmentService.confirmAppointment(id);
        }
        return ResponseEntity.ok("Appointment confirmed successfully.");
    }

    @PutMapping("/{id}/admin-cancel")
    @PreAuthorize("hasAnyRole('HOSPITAL_ADMINISTRATOR', 'ADMIN')")
    public ResponseEntity<String> adminCancelAppointment(@PathVariable Integer id) {
        appointmentService.cancelAppointment(id, "HOSPITAL_ADMINISTRATOR", true);
        return ResponseEntity.ok("Appointment cancelled by Admin. Slot is now AVAILABLE.");
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<String> cancel(@PathVariable Integer id, Principal principal) {
        String username = principal.getName();

        boolean isAdmin = principal instanceof org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                && ((org.springframework.security.authentication.UsernamePasswordAuthenticationToken) principal)
                .getAuthorities().stream().anyMatch(a ->
                        a.getAuthority().equals("ROLE_HOSPITAL_ADMINISTRATOR")
                                || a.getAuthority().equals("ROLE_ADMIN"));

        boolean isDoctor = principal instanceof org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                && ((org.springframework.security.authentication.UsernamePasswordAuthenticationToken) principal)
                .getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));

        if (isDoctor && !isAdmin) {
            appointmentService.cancelAppointmentByDoctor(id, username);
        } else {
            appointmentService.cancelAppointment(id, username, isAdmin);
        }
        return ResponseEntity.ok("Appointment cancelled successfully");
    }
}
