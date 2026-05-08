package com.cognizant.appointmentservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class User {
    @JsonAlias("id")
    private Integer userID;
    private Integer hospitalid;
    private String name;
    private String role;
    private String email;
    private String password;
}
