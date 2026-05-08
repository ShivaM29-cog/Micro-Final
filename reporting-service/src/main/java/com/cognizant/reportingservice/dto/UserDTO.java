package com.cognizant.reportingservice.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Integer userID;
    private String name;
    private String role;
    private String email;
    private String phone;
    private String status;
}
