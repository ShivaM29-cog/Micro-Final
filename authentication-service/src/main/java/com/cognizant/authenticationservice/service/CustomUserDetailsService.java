package com.cognizant.authenticationservice.service;

import com.cognizant.authenticationservice.dto.User;
import com.cognizant.authenticationservice.feignclient.UserClient;
import com.netflix.discovery.converters.Auto;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

   @Autowired
    UserClient userClient;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
       User user=userClient.findUserByUsername(email);
        SimpleGrantedAuthority authority=new SimpleGrantedAuthority("ROLE_"+user.getRole().toUpperCase());
        return new org.springframework.security.core.userdetails.User(user.getEmail(),user.getPassword(), List.of(authority));

    }
}
