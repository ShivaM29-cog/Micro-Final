package com.cognizant.notificationservice.dto;

import lombok.Data;

@Data
public class User {

    private Integer id;
    private String email;
    private String password;
    private String role;
}
