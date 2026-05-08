package com.cognizant.reportingservice.feignclient;

import com.cognizant.reportingservice.dto.User;
import com.cognizant.reportingservice.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "USER-SERVICE")
public interface UserClient {

    @GetMapping("/users/internal/auth/{email}")
    User findUserByUsername(@PathVariable("email") String email);

    @GetMapping("/users")
    List<UserDTO> getAllUsers(@RequestParam(value = "status", required = false) String status);
}

