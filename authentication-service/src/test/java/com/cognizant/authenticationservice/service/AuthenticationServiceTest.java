package com.cognizant.authenticationservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cognizant.authenticationservice.dto.LoginRequest;
import com.cognizant.authenticationservice.dto.PatientRegisterRequest;
import com.cognizant.authenticationservice.dto.PatientResponse;
import com.cognizant.authenticationservice.dto.User;
import com.cognizant.authenticationservice.exception.ResourceNotFoundException;
import com.cognizant.authenticationservice.feignclient.UserClient;
import com.cognizant.authenticationservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private UserClient userClient;
    @Mock
    private Authentication authentication;
    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    void loginReturnsJwtTokenWhenAccountExists() {
        LoginRequest request = new LoginRequest("user@example.com", "password");
        when(userClient.findUserByUsername("user@example.com")).thenReturn(new User());
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("jwt-token");

        assertThat(authenticationService.login(request)).isEqualTo("jwt-token");
    }

    @Test
    void loginReturnsAccountNotFoundWhenUserServiceHasNoUser() {
        LoginRequest request = new LoginRequest("missing@example.com", "password");
        when(userClient.findUserByUsername("missing@example.com")).thenThrow(new ResourceNotFoundException("missing"));

        assertThatThrownBy(() -> authenticationService.login(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Account not found");
    }

    @Test
    void registerDelegatesToUserService() {
        PatientRegisterRequest request = new PatientRegisterRequest();
        PatientResponse response = new PatientResponse();
        when(userClient.register(request)).thenReturn(response);

        assertThat(authenticationService.register(request)).isSameAs(response);
    }
}
