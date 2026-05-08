package com.cognizant.reportingservice.service;

import com.cognizant.reportingservice.dto.User;
import com.cognizant.reportingservice.feignclient.UserClient;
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
@RequiredArgsConstructor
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

            String roleName = normalizeRole(user.getRole());
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + roleName);

            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword(),
                    List.of(authority)
            );

        } catch (Exception e) {
            // Gracefully handle FeignClient exceptions if user-service is down or throws 404
            log.error("Failed to fetch user details for '{}' from user-service: {}", email, e.getMessage());
            throw new UsernameNotFoundException("Could not authenticate user due to internal service error.");
        }
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "USER";
        }
        String normalized = role.trim()
                .replaceFirst("(?i)^ROLE_", "")
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase();
        return switch (normalized) {
            case "ADMIN", "HOSPITAL_ADMIN", "HOSPITAL_ADMINISTRATION" -> "HOSPITAL_ADMINISTRATOR";
            default -> normalized;
        };
    }
}
