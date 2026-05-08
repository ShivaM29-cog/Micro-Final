package com.cognizant.appointmentservice.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentDTO {
    private Integer appointmentid;
    private LocalDate date;
    private String status;
    private LocalTime time;
    private Integer doctorid;
    private Integer hospitalid;
    private Integer patientid;
}