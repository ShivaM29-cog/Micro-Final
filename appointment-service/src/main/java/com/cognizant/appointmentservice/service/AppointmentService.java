package com.cognizant.appointmentservice.service;

import com.cognizant.appointmentservice.dao.AppointmentRepository;
import com.cognizant.appointmentservice.dao.ScheduleRepository;
import com.cognizant.appointmentservice.dto.PatientResponse;

import com.cognizant.appointmentservice.entity.Appointment;
import com.cognizant.appointmentservice.entity.Schedule;
import com.cognizant.appointmentservice.dto.AppointmentDTO;
import com.cognizant.appointmentservice.dto.ScheduleResponseDTO;
import com.cognizant.appointmentservice.exception.AccessDeniedException;
import com.cognizant.appointmentservice.exception.ResourceNotFoundException;
import com.cognizant.appointmentservice.feignclient.PatientClient;
import com.cognizant.appointmentservice.dto.SlotResponseDTO;
import com.cognizant.appointmentservice.dto.DoctorSearchDTO;
import com.cognizant.appointmentservice.feignclient.UserClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ScheduleRepository scheduleRepository;

    private final UserClient userClient;
    private final PatientClient patientClient;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Transactional
    public void setAvailability(Integer doctorid, LocalDate date, List<Integer> startHours, String username) {
        validateDoctorOwner(doctorid, username);
        for (Integer hour : startHours) {
            // Create one record per hour
            Schedule slot = Schedule.builder()
                    .doctorid(doctorid)
                    .availableDate(date)
                    .startHour(hour)
                    .status("AVAILABLE")
                    .build();
            scheduleRepository.save(slot);
        }
    }

    public List<SlotResponseDTO> getAvailableSlots(Integer doctorId, LocalDate date) {
        // 1. Fetch the records from the DB (1 record = 1 hour)
        List<Schedule> slots = scheduleRepository.findByDoctoridAndAvailableDateAndStatus(doctorId, date, "AVAILABLE");

        // 2. Map directly to DTO (No calculation, no splitting)
        return slots.stream()
                .map(slot -> new SlotResponseDTO(
                        slot.getId(),
                        slot.getStartHour() + ":00 - " + (slot.getStartHour() + 1) + ":00"
                ))
                .collect(Collectors.toList());
    }

    public List<ScheduleResponseDTO> getSchedulesByDoctor(Integer doctorId, String username) {
        validateDoctorOwner(doctorId, username);
        return scheduleRepository.findByDoctorid(doctorId).stream()
                .map(this::mapScheduleToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentDTO bookAppointment(Integer patientid, Integer scheduleid, LocalTime requestedTime) {
        // 1. Fetch the specific 1-hour slot
        Schedule slot = scheduleRepository.findById(scheduleid)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found"));

        // 2. Simple check: Is it available?
        if (!"AVAILABLE".equals(slot.getStatus())) {
            throw new RuntimeException("This slot is already booked.");
        }

        // 3. Mark as booked
        slot.setStatus("BOOKED");
        scheduleRepository.save(slot); // @Version handles concurrency automatically

        // 4. Create the Appointment
        Appointment app = Appointment.builder()
                .patientid(patientid)
                .doctorid(slot.getDoctorid())
                .scheduleid(slot.getId())
                .date(slot.getAvailableDate())
                .time(LocalTime.of(slot.getStartHour(), 0)) // 9:00, 10:00, etc.
                .status(Appointment.STATUS_PENDING)
                .build();

        return mapToDTO(appointmentRepository.save(app));
    }

    @Transactional
    public AppointmentDTO bookAppointmentForPatient(Integer scheduleid, LocalTime requestedTime, String username) {
        Integer patientUserId = getUserIdFromUsername(username);
        PatientResponse patient = getPatientForUser(patientUserId);
        checkPatientStatus(patient);
        return bookAppointment(patient.getPatientID(), scheduleid, requestedTime);
    }

    @Transactional
    public void confirmAppointment(Integer appointmentid) {
        Appointment app = appointmentRepository.findById(appointmentid)
                .orElseThrow(() -> new RuntimeException("Appointment not found."));

        // FIX: Status Flow - Only PENDING can be confirmed
        if (!Appointment.STATUS_PENDING.equals(app.getStatus())) {
            throw new RuntimeException("Status Error: Cannot confirm an appointment that is " + app.getStatus());
        }

        app.setStatus(Appointment.STATUS_CONFIRMED);
        appointmentRepository.save(app);
    }

    @Transactional
    public void confirmAppointmentByDoctor(Integer appointmentid, String username) {
        Appointment app = appointmentRepository.findById(appointmentid)
                .orElseThrow(() -> new RuntimeException("Appointment not found."));
        Integer doctorId = getUserIdFromUsername(username);
        if (!app.getDoctorid().equals(doctorId)) {
            throw new AccessDeniedException("Access Denied: You are not authorized to confirm this appointment.");
        }
        confirmAppointment(appointmentid);
    }

    @Transactional
    public void cancelAppointment(Integer appointmentId, String username, boolean isAdmin) {
        // 1. Fetch appointment (Use your custom ResourceNotFoundException)
        Appointment app = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + appointmentId));

        // 2. Authorization Logic
        if (!isAdmin) {
            Integer requestorId = getUserIdFromUsername(username);

            if (!app.getPatientid().equals(requestorId)) {
                // This will be caught by GlobalExceptionHandler as 403 Forbidden
                throw new AccessDeniedException("Access Denied: You are not authorized to cancel this appointment.");
            }
        }

        // 3. Status Validation
        if (Appointment.STATUS_CHECKED_IN.equals(app.getStatus())) {
            throw new RuntimeException("Status Error: Cannot cancel an appointment that is already CHECKED_IN.");
        }

        if (Appointment.STATUS_CANCELLED.equals(app.getStatus())) {
            throw new RuntimeException("Appointment is already cancelled.");
        }

        // 4. Update Status
        app.setStatus(Appointment.STATUS_CANCELLED);
        appointmentRepository.save(app);

        // 5. Release the specific schedule slot
        // Added validation here too in case the slot was manually deleted/tampered with
        Schedule slot = scheduleRepository.findById(app.getScheduleid())
                .orElseThrow(() -> new ResourceNotFoundException("Associated schedule slot not found."));

        slot.setStatus("AVAILABLE");
        scheduleRepository.save(slot);
    }

    @Transactional
    public void cancelAppointmentByDoctor(Integer appointmentId, String username) {
        Appointment app = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + appointmentId));
        Integer doctorId = getUserIdFromUsername(username);
        if (!app.getDoctorid().equals(doctorId)) {
            throw new AccessDeniedException("Access Denied: You are not authorized to cancel this appointment.");
        }
        cancelAppointment(appointmentId, username, true);
    }

    @Transactional
    public void checkInPatient(Integer appointmentid) {
        Appointment app = appointmentRepository.findById(appointmentid)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + appointmentid));

        if (Appointment.STATUS_CANCELLED.equals(app.getStatus())) {
            throw new RuntimeException("Cannot check-in: This appointment has been CANCELLED.");
        }

        app.setStatus(Appointment.STATUS_CHECKED_IN);
        appointmentRepository.save(app);
        log.info("Patient checked in for appointment ID: {}", appointmentid);
    }

    private void validateUserExists(Integer userId, String roleLabel) {
        try {
            var user = userClient.findUserById(userId);
            if (user == null) {
                throw new RuntimeException("Validation Error: " + roleLabel + " ID " + userId + " does not exist.");
            }
        } catch (Exception e) {
            log.error("Validation failed: {}", e.getMessage());
            throw new RuntimeException("Validation Error: Unable to verify " + roleLabel + " at this time.");
        }
    }

    public List<AppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public AppointmentDTO getAppointmentById(Integer appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + appointmentId));
    }

    public List<AppointmentDTO> getAppointmentsByPatient(Integer patientid, String username) {
        Integer patientUserId = getUserIdFromUsername(username);
        PatientResponse patient = patientClient.getPatientById(patientid);
        if (patient == null) {
            throw new ResourceNotFoundException("Patient not found");
        }
        if (!patientUserId.equals(patient.getUserID())) {
            throw new AccessDeniedException("Access Denied: You can only view your own appointments.");
        }
        List<Appointment> appointments = appointmentRepository.findByPatientid(patientid);
        if (appointments.isEmpty()) {
            appointments = appointmentRepository.findByPatientid(patientUserId);
        }
        return appointments.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private AppointmentDTO mapToDTO(Appointment app) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setAppointmentid(app.getAppointmentid());
        dto.setDate(app.getDate());
        dto.setTime(app.getTime());
        dto.setStatus(app.getStatus());
        dto.setDoctorid(app.getDoctorid());
        dto.setPatientid(app.getPatientid());
        dto.setHospitalid(app.getHospitalid());
        return dto;
    }
    private PatientResponse getPatientForUser(Integer userId) {
        PatientResponse patient = patientClient.getPatientByUserId(userId);
        if(patient==null)
        throw new ResourceNotFoundException("Patient not found for user: " + userId);
        return patient;
    }

    private void checkPatientStatus(PatientResponse patient) {
        if ("Pending".equalsIgnoreCase(patient.getStatus())) {
            log.warn("Pending patient {} attempted to book appointment", patient.getPatientID());
            throw new AccessDeniedException(
                    "Access Denied: Your account is pending admin approval. You can only upload documents and update your profile until your account is activated.");
        }
    }

    private Integer getUserIdFromUsername(String email) {
        var user = userClient.findUserByUsername(email);
        if (user == null || user.getUserID() == null) {
            throw new ResourceNotFoundException("Logged-in user could not be resolved: " + email);
        }
        return user.getUserID();
    }

    public List<DoctorSearchDTO> getDoctorsBySpecialty(String specialty) {
        return userClient.findDoctorsBySpecialty(specialty);
    }

    public List<DoctorSearchDTO> getAllDoctors() {
        return userClient.findAllDoctors();
    }
    // Existing Admin method is already implemented as getAllAppointments()

    public List<AppointmentDTO> getAppointmentsByDoctor(Integer doctorid, String username) {
        validateDoctorOwner(doctorid, username);
        return appointmentRepository.findByDoctorid(doctorid).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private void validateDoctorOwner(Integer doctorid, String username) {
        Integer currentDoctorId = getUserIdFromUsername(username);
        if (!doctorid.equals(currentDoctorId)) {
            throw new AccessDeniedException("Access Denied: You can only access your own doctor schedule.");
        }
    }

    private ScheduleResponseDTO mapScheduleToDTO(Schedule schedule) {
        return new ScheduleResponseDTO(
                schedule.getId(),
                schedule.getDoctorid(),
                schedule.getAvailableDate(),
                schedule.getStartHour(),
                schedule.getStartHour() + ":00 - " + (schedule.getStartHour() + 1) + ":00",
                schedule.getStatus()
        );
    }
}
