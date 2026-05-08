package com.cognizant.complianceservice.service;

import com.cognizant.complianceservice.dto.User;
import com.cognizant.complianceservice.feignclient.UserClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor // 1. Uses Constructor Injection (Best Practice)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserClient userClient;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        try {
            // Fetch user from USER-SERVICE
            User user = userClient.findUserByUsername(email);

            if (user == null) {
                throw new UsernameNotFoundException("User not found with email: " + email);
            }

            // 2. Null safety check for the role
            String roleName = (user.getRole() != null) ? user.getRole().toUpperCase() : "USER";
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + roleName);

            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword(),
                    List.of(authority)
            );

        } catch (Exception e) {
            // 3. Gracefully handle FeignClient exceptions if user-service is down or throws 404
            log.error("Failed to fetch user details for '{}' from user-service: {}", email, e.getMessage());
            throw new UsernameNotFoundException("Could not authenticate user due to internal service error.");
        }
    }
}