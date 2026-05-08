package com.cognizant.appointmentservice.dao;

import com.cognizant.appointmentservice.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {

    List<Schedule> findByDoctorid(Integer doctorid);

    List<Schedule> findByDoctoridAndStatus(Integer doctorid, String status);

    List<Schedule> findByDoctoridAndAvailableDateAndStatus(Integer doctorid, LocalDate date, String status);

    List<Schedule> findByDoctoridAndAvailableDate(Integer doctorid, LocalDate availableDate);
}