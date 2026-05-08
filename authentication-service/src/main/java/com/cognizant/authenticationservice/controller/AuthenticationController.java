package com.cognizant.authenticationservice.controller;


import com.cognizant.authenticationservice.dto.LoginRequest;
import com.cognizant.authenticationservice.dto.PatientRegisterRequest;
import com.cognizant.authenticationservice.dto.PatientResponse;
import com.cognizant.authenticationservice.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Slf4j
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    @PostMapping("/login")
    public String userLogin(@RequestBody LoginRequest loginRequestDTO)
    {
        log.info("auth/login");
     return authenticationService.login(loginRequestDTO);
    }

    @PostMapping("/register")
    public ResponseEntity<PatientResponse> register(@Valid @RequestBody PatientRegisterRequest req) {
        return new ResponseEntity<>(authenticationService.register(req), HttpStatus.CREATED);
    }
}
