package com.cognizant.appointmentservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cognizant.appointmentservice.dao.AppointmentRepository;
import com.cognizant.appointmentservice.dao.ScheduleRepository;
import com.cognizant.appointmentservice.dto.DoctorSearchDTO;
import com.cognizant.appointmentservice.dto.PatientResponse;
import com.cognizant.appointmentservice.dto.User;
import com.cognizant.appointmentservice.entity.Appointment;
import com.cognizant.appointmentservice.entity.Schedule;
import com.cognizant.appointmentservice.exception.AccessDeniedException;
import com.cognizant.appointmentservice.exception.ResourceNotFoundException;
import com.cognizant.appointmentservice.feignclient.PatientClient;
import com.cognizant.appointmentservice.feignclient.UserClient;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private UserClient userClient;
    @Mock
    private PatientClient patientClient;

    @InjectMocks
    private AppointmentService appointmentService;

    @Test
    void bookAppointmentMarksSlotBookedAndCreatesPendingAppointment() {
        Schedule slot = Schedule.builder().id(5).doctorid(20).availableDate(LocalDate.of(2026, 5, 7)).startHour(9).status("AVAILABLE").build();
        Appointment saved = Appointment.builder().appointmentid(1).patientid(10).doctorid(20).scheduleid(5).date(slot.getAvailableDate()).time(LocalTime.of(9, 0)).status(Appointment.STATUS_PENDING).build();
        when(scheduleRepository.findById(5)).thenReturn(Optional.of(slot));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(saved);

        assertThat(appointmentService.bookAppointment(10, 5, LocalTime.of(9, 0)).getStatus()).isEqualTo(Appointment.STATUS_PENDING);
        assertThat(slot.getStatus()).isEqualTo("BOOKED");
        verify(scheduleRepository).save(slot);
    }

    @Test
    void confirmAppointmentRejectsNonPendingStatus() {
        Appointment appointment = Appointment.builder().appointmentid(1).status(Appointment.STATUS_CANCELLED).build();
        when(appointmentRepository.findById(1)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> appointmentService.confirmAppointment(1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Cannot confirm");
    }

    @Test
    void doctorCannotConfirmAnotherDoctorsAppointment() {
        Appointment appointment = Appointment.builder().appointmentid(1).doctorid(20).status(Appointment.STATUS_PENDING).build();
        User user = new User();
        user.setUserID(99);
        when(appointmentRepository.findById(1)).thenReturn(Optional.of(appointment));
        when(userClient.findUserByUsername("doctor@example.com")).thenReturn(user);

        assertThatThrownBy(() -> appointmentService.confirmAppointmentByDoctor(1, "doctor@example.com"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getAppointmentByIdThrowsWhenMissing() {
        when(appointmentRepository.findById(404)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> appointmentService.getAppointmentById(404))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getDoctorsBySpecialtyDelegatesToUserService() {
        when(userClient.findDoctorsBySpecialty("Cardiology")).thenReturn(List.of(new DoctorSearchDTO(1, "Dr Rao", "Cardiology")));

        assertThat(appointmentService.getDoctorsBySpecialty("Cardiology")).hasSize(1);
    }

    @Test
    void bookAppointmentForPatientStoresResolvedPatientId() {
        User user = new User();
        user.setUserID(10);
        PatientResponse patient = new PatientResponse();
        patient.setPatientID(55);
        patient.setUserID(10);
        patient.setStatus("APPROVED");
        Schedule slot = Schedule.builder()
                .id(5)
                .doctorid(20)
                .availableDate(LocalDate.of(2026, 5, 7))
                .startHour(9)
                .status("AVAILABLE")
                .build();
        Appointment saved = Appointment.builder()
                .appointmentid(1)
                .patientid(55)
                .doctorid(20)
                .scheduleid(5)
                .date(slot.getAvailableDate())
                .time(LocalTime.of(9, 0))
                .status(Appointment.STATUS_PENDING)
                .build();
        when(userClient.findUserByUsername("patient@example.com")).thenReturn(user);
        when(patientClient.getPatientByUserId(10)).thenReturn(patient);
        when(scheduleRepository.findById(5)).thenReturn(Optional.of(slot));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(saved);

        assertThat(appointmentService.bookAppointmentForPatient(5, LocalTime.of(9, 0), "patient@example.com").getPatientid())
                .isEqualTo(55);
    }

    @Test
    void getAppointmentsByPatientAllowsOwnerByPatientRecordUserId() {
        User user = new User();
        user.setUserID(10);
        PatientResponse patient = new PatientResponse();
        patient.setPatientID(55);
        patient.setUserID(10);
        Appointment appointment = Appointment.builder()
                .appointmentid(1)
                .patientid(55)
                .doctorid(20)
                .date(LocalDate.of(2026, 5, 7))
                .time(LocalTime.of(9, 0))
                .status(Appointment.STATUS_CONFIRMED)
                .build();
        when(userClient.findUserByUsername("patient@example.com")).thenReturn(user);
        when(patientClient.getPatientById(55)).thenReturn(patient);
        when(appointmentRepository.findByPatientid(55)).thenReturn(List.of(appointment));

        assertThat(appointmentService.getAppointmentsByPatient(55, "patient@example.com")).hasSize(1);
    }
}
