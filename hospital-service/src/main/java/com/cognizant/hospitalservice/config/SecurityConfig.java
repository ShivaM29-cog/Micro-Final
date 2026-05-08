package com.cognizant.hospitalservice.config;

import com.cognizant.hospitalservice.filter.JwtAuthenticationFilter;
import com.cognizant.hospitalservice.security.JwtAccessDeniedHandler;
import com.cognizant.hospitalservice.security.JwtAuthenticationEntryPoint;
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
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST,   "/api/hospitals").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/hospitals/*").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/hospitals/*").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET,    "/api/hospitals/**").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/resources").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/resources/*").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/resources/*").hasAnyRole("HOSPITAL_ADMINISTRATOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET,    "/api/resources/**").authenticated()
                        .anyRequest().authenticated())
//                        .anyRequest().permitAll())
                        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();

    }
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }
}
