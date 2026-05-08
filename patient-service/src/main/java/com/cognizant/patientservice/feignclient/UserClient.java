package com.cognizant.patientservice.feignclient;

import com.cognizant.patientservice.dto.User;
import com.cognizant.patientservice.dto.UserStatusRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name="USER-SERVICE")
public interface UserClient {

    @GetMapping("/users/internal/auth/{email}")
    User findUserByUsername(@PathVariable("email") String email);

    @GetMapping("/users/{id}")
    User getUserById(@PathVariable("id") Integer id);

    // NEW: Method to sync status back to User table
    @PutMapping("/users/{userId}/status")
    void updateUserStatus(@PathVariable("userId") Integer userId,
                          @RequestBody UserStatusRequest req,
                          @RequestParam("adminId") Integer adminId);
}

