package com.cognizant.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthUserResponse {
    private Integer userID;
    private String name;
    private String role;
    private String email;
    private String password;
}
