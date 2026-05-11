package com.cognizant.complianceservice.config;

import com.cognizant.complianceservice.filter.JwtAuthenticationFilter;
import com.cognizant.complianceservice.security.JwtAccessDeniedHandler;
import com.cognizant.complianceservice.security.JwtAuthenticationEntryPoint;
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

    // Removed @Autowired and made private final for consistency with @RequiredArgsConstructor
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
                        // Compliance Officer Endpoints
                        .requestMatchers(HttpMethod.POST,"/api/audit-log/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/compliance").hasRole("COMPLIANCE_OFFICER")
                        .requestMatchers(HttpMethod.PUT,  "/api/compliance/*").hasRole("COMPLIANCE_OFFICER")
                        .requestMatchers(HttpMethod.GET,  "/api/compliance/audit-logs").hasAnyRole("COMPLIANCE_OFFICER", "HOSPITAL_ADMINISTRATOR", "GOVERNMENT_AUDITOR")
                        .requestMatchers(HttpMethod.GET,  "/api/compliance").hasAnyRole("COMPLIANCE_OFFICER", "HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER")

                        // Government auditor endpoints
                        .requestMatchers(HttpMethod.POST, "/api/audits").hasRole("GOVERNMENT_AUDITOR")
                        .requestMatchers(HttpMethod.PUT,  "/api/audits/*").hasRole("GOVERNMENT_AUDITOR")
                        .requestMatchers(HttpMethod.GET,  "/api/audits/**").hasAnyRole("GOVERNMENT_AUDITOR", "HOSPITAL_ADMINISTRATOR", "ADMIN", "PROGRAM_MANAGER")

                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
