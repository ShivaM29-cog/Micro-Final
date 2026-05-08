package com.cognizant.appointmentservice.dao;

import com.cognizant.appointmentservice.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    List<Appointment> findByPatientid(Integer patientid);

    List<Appointment> findByDoctorid(Integer doctorid);

    List<Appointment> findByHospitalid(Integer hospitalid);

    List<Appointment> findByDoctoridAndDate(Integer doctorid, LocalDate date);

    boolean existsByDoctoridAndDateAndTime(Integer doctorid, LocalDate date, LocalTime time);
}