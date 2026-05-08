package com.cognizant.authenticationservice.service;

import com.cognizant.authenticationservice.dto.LoginRequest;
import com.cognizant.authenticationservice.dto.PatientRegisterRequest;
import com.cognizant.authenticationservice.dto.PatientResponse;
import com.cognizant.authenticationservice.exception.ResourceNotFoundException;
import com.cognizant.authenticationservice.feignclient.UserClient;
import com.cognizant.authenticationservice.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class AuthenticationService {


    private AuthenticationManager authenticationManager;

    private JwtUtil jwtUtil;
    private UserClient userClient;
    public String login(LoginRequest loginRequestDTO)
    {
        log.info("User with email:{} tried to login",loginRequestDTO.getEmail());
        try {
            userClient.findUserByUsername(loginRequestDTO.getEmail());
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Account not found. Please register instead.");
        }
        Authentication authentication=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequestDTO.getEmail(),loginRequestDTO.getPassword()));
        UserDetails userDetails=(UserDetails) authentication.getPrincipal();
        String token=jwtUtil.generateToken(userDetails);
        log.info("Login Successfull for User: {}",userDetails.getUsername());
        return token;
    }

    public PatientResponse register(PatientRegisterRequest req) {
    return userClient.register(req);
    }
}
