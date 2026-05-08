package com.cognizant.patientservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class User {
    @JsonAlias({"userID", "userid", "userId"})
    @JsonProperty("userID")
    private Integer userID;
    private String name;
    private String role;
    private String email;
    private String password;
}
