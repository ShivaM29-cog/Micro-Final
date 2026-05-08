package com.cognizant.userservice.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserDTO {
    private Integer userID;
    private String name;
    private String role;
    private String email;

    public UserDTO(Integer userID, String name, String role) {
    }
    // We don't include 'password' because the Treatment Service
    // should never see the user's password!
}
// THIS FILE IS ADDITIONALLY CREATED BY GOWTHAMAN