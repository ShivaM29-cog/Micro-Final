package com.cognizant.complianceservice.feignclient;

import com.cognizant.complianceservice.dto.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="USER-SERVICE")
public interface UserClient {

    @GetMapping("/users/internal/auth/{email}")
    User findUserByUsername(@PathVariable("email") String email);

    // Add this new endpoint to fetch user by ID
    @GetMapping("/users/{id}")
    User getUserById(@PathVariable("id") Integer id);
}
