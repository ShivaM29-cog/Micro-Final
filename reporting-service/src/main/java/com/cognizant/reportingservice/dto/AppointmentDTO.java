package com.cognizant.reportingservice.dto;

import lombok.Data;

@Data
public class AppointmentDTO {
    private Integer appointmentid;
    private String date;
    private String status;
    private String time;
    private Integer doctorid;
    private Integer hospitalid;
    private Integer patientid;
}
