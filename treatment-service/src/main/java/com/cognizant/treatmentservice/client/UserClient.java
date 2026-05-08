package com.cognizant.treatmentservice.client;

import com.cognizant.treatmentservice.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/users/search/{email}")
    UserDTO getUserByEmail(@PathVariable("email") String email);
    @GetMapping("/users/{id}")
    UserDTO getUserById(@PathVariable("id") Integer id);

    @GetMapping("/users")
    List<UserDTO> getAllUsers(@RequestParam(value = "status", required = false) String status);
}
