package com.cognizant.notificationservice.config;

import com.cognizant.notificationservice.filter.JwtAuthenticationFilter;
import com.cognizant.notificationservice.security.JwtAccessDeniedHandler;
import com.cognizant.notificationservice.security.JwtAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    @Autowired
    JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf->csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/notifications/user/*").hasAnyRole("PATIENT", "DOCTOR", "HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER", "COMPLIANCE_OFFICER", "GOVERNMENT_AUDITOR")
                        .requestMatchers(HttpMethod.GET, "/api/notifications/user/*/unread").hasAnyRole("PATIENT", "DOCTOR", "HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER", "COMPLIANCE_OFFICER", "GOVERNMENT_AUDITOR")
                        .requestMatchers(HttpMethod.PUT, "/api/notifications/*/read").hasAnyRole("PATIENT", "DOCTOR", "HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER", "COMPLIANCE_OFFICER", "GOVERNMENT_AUDITOR")
                        .requestMatchers(HttpMethod.GET, "/api/notifications/all").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/notifications/create").permitAll() // Internal call
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();

    }
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }
}
