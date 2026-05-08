package com.cognizant.patientservice.config;

import com.cognizant.patientservice.filter.JwtAuthenticationFilter;
import com.cognizant.patientservice.security.JwtAccessDeniedHandler;
import com.cognizant.patientservice.security.JwtAuthenticationEntryPoint;
import com.netflix.discovery.converters.Auto;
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
    private JwtAuthenticationFilter jwtAuthenticationFilter;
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
                        .requestMatchers(HttpMethod.POST, "/api/patients/register/*").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/api/patients/documents/all").hasAnyRole("HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/patients/documents/*/status").hasAnyRole("HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/api/patients/user/*").hasAnyRole("PATIENT","DOCTOR","HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/api/patients/*/history").hasAnyRole("PATIENT","DOCTOR","HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/api/patients/*/documents").hasAnyRole("PATIENT","HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/api/patients/*/summary").hasAnyRole("PATIENT","DOCTOR","HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/patients/documents").hasAnyRole("PATIENT","HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/api/patients/*").hasAnyRole("PATIENT","DOCTOR","HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/patients/*").hasAnyRole("PATIENT","HOSPITAL_ADMINISTRATOR","ADMIN")
                        .requestMatchers(HttpMethod.PUT,"/api/patients/*/status").hasAnyRole("HOSPITAL_ADMINISTRATOR","ADMIN")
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
