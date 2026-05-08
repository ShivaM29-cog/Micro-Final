package com.cognizant.appointmentservice.service;


import com.cognizant.appointmentservice.dto.User;
import com.cognizant.appointmentservice.feignclient.UserClient;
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
       if(user==null)
           throw new UsernameNotFoundException("User not found with email");
        SimpleGrantedAuthority authority=new SimpleGrantedAuthority("ROLE_"+user.getRole().toUpperCase());
        return new org.springframework.security.core.userdetails.User(user.getEmail(),user.getPassword(), List.of(authority));

    }
}
