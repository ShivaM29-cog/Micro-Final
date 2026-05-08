package com.cognizant.authenticationservice.dto;

import lombok.Data;

@Data
public class User {

    private Integer userID;
    private String name;
    private String role;
    private String email;
    private String password;
}
