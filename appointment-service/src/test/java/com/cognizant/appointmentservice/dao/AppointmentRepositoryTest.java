package com.cognizant.appointmentservice.dao;

import static org.assertj.core.api.Assertions.assertThat;

import com.cognizant.appointmentservice.entity.Appointment;
import com.cognizant.appointmentservice.entity.Schedule;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class AppointmentRepositoryTest {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Test
    void findersReturnAppointmentsForPatientDoctorHospitalAndDate() {
        Appointment appointment = Appointment.builder()
                .patientid(10)
                .doctorid(20)
                .hospitalid(30)
                .scheduleid(40)
                .date(LocalDate.of(2026, 5, 7))
                .time(LocalTime.of(9, 0))
                .status(Appointment.STATUS_PENDING)
                .build();
        appointmentRepository.save(appointment);

        assertThat(appointmentRepository.findByPatientid(10)).hasSize(1);
        assertThat(appointmentRepository.findByDoctorid(20)).hasSize(1);
        assertThat(appointmentRepository.findByHospitalid(30)).hasSize(1);
        assertThat(appointmentRepository.findByDoctoridAndDate(20, LocalDate.of(2026, 5, 7))).hasSize(1);
        assertThat(appointmentRepository.existsByDoctoridAndDateAndTime(20, LocalDate.of(2026, 5, 7), LocalTime.of(9, 0))).isTrue();
        assertThat(appointmentRepository.findByPatientid(999)).isEmpty();
    }

    @Test
    void scheduleFindersReturnMatchingAvailability() {
        Schedule available = Schedule.builder()
                .doctorid(20)
                .availableDate(LocalDate.of(2026, 5, 8))
                .startHour(10)
                .status("AVAILABLE")
                .build();
        Schedule booked = Schedule.builder()
                .doctorid(20)
                .availableDate(LocalDate.of(2026, 5, 8))
                .startHour(11)
                .status("BOOKED")
                .build();
        scheduleRepository.save(available);
        scheduleRepository.save(booked);

        assertThat(scheduleRepository.findByDoctorid(20)).hasSize(2);
        assertThat(scheduleRepository.findByDoctoridAndStatus(20, "AVAILABLE")).hasSize(1);
        assertThat(scheduleRepository.findByDoctoridAndAvailableDateAndStatus(20, LocalDate.of(2026, 5, 8), "AVAILABLE")).hasSize(1);
        assertThat(scheduleRepository.findByDoctoridAndAvailableDate(20, LocalDate.of(2026, 5, 8))).hasSize(2);
        assertThat(scheduleRepository.findByDoctorid(999)).isEmpty();
    }
}
