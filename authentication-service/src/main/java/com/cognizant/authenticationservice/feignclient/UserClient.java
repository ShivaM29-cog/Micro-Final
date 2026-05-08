package com.cognizant.authenticationservice.feignclient;


import com.cognizant.authenticationservice.dto.PatientRegisterRequest;
import com.cognizant.authenticationservice.dto.PatientResponse;
import com.cognizant.authenticationservice.dto.User;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="USER-SERVICE")
public interface UserClient {

    @GetMapping("/users/internal/auth/{email}")
     User findUserByUsername(@PathVariable("email") String email);

    @PostMapping("/users/register")
     PatientResponse register(@Valid @RequestBody PatientRegisterRequest req);
}

