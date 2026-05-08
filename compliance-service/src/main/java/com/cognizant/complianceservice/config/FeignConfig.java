package com.cognizant.complianceservice.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignConfig implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        // Grab the current HTTP request context
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            // Extract the Authorization header (the JWT token)
            String authHeader = request.getHeader("Authorization");

            // If the token exists, attach it to the outgoing Feign request
            if (authHeader != null) {
                requestTemplate.header("Authorization", authHeader);
            }
        }
    }
}