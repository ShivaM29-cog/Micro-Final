package com.cognizant.appointmentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SlotResponseDTO {
    private Integer scheduleid;
    private String timeRange;
}
