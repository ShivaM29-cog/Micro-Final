package com.cognizant.reportingservice.dto;

import lombok.Data;

@Data
public class HospitalDTO {
    private Integer hospitalID;
    private String name;
    private String location;
    private Integer capacity;
    private String status;
}
