package com.cognizant.appointmentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ScheduleResponseDTO {
    private Integer scheduleid;
    private Integer doctorid;
    private LocalDate availableDate;
    private Integer startHour;
    private String timeRange;
    private String status;
}
