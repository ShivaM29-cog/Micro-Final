package com.cognizant.appointmentservice.config;


import com.cognizant.appointmentservice.filter.JwtAuthenticationFilter;
import com.cognizant.appointmentservice.security.JwtAccessDeniedHandler;
import com.cognizant.appointmentservice.security.JwtAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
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
                        .requestMatchers(HttpMethod.POST, "/api/appointments/book").hasRole("PATIENT")
                        .requestMatchers(HttpMethod.DELETE,  "/api/appointments/*/cancel").hasAnyRole("PATIENT", "DOCTOR", "HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/api/appointments").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/api/appointments/patient/*").hasRole("PATIENT")
                        .requestMatchers(HttpMethod.GET,  "/api/appointments/doctor/*").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.GET,  "/api/appointments/schedule/doctor/*").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.PUT,  "/api/appointments/checkin/*").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/appointments/*/confirm").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN", "DOCTOR")
                        .requestMatchers(HttpMethod.GET,  "/api/appointments/all").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER")
                        .requestMatchers(HttpMethod.GET,  "/api/appointments/*").hasAnyRole("DOCTOR", "HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER", "COMPLIANCE_OFFICER")
                        .requestMatchers(HttpMethod.POST,"/api/appointments/availability").hasRole("DOCTOR")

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
