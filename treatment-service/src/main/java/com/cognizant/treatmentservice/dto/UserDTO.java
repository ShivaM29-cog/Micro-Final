package com.cognizant.treatmentservice.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Integer userID;
    private String name;
    private String role;
    private String email;
    // We don't include 'password' because the Treatment Service
    // should never see the user's password!
}