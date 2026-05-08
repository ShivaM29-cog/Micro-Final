package com.cognizant.reportingservice.config;

import com.cognizant.reportingservice.filter.JwtAuthenticationFilter;
import com.cognizant.reportingservice.security.JwtAccessDeniedHandler;
import com.cognizant.reportingservice.security.JwtAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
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

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        // Dashboard summary — HOSPITAL_ADMINISTRATOR + PROGRAM_MANAGER (read-only)
                        .requestMatchers(HttpMethod.GET, "/api/reports/dashboard").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER")

                        // Generate report — HOSPITAL_ADMINISTRATOR only
                        .requestMatchers(HttpMethod.POST, "/api/reports").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")

                        // List / view reports — HOSPITAL_ADMINISTRATOR + PROGRAM_MANAGER
                        .requestMatchers(HttpMethod.GET, "/api/reports/**").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER")

                        // Delete report — HOSPITAL_ADMINISTRATOR only
                        .requestMatchers(HttpMethod.DELETE, "/api/reports/*").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")

                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
