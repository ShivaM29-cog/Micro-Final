package com.cognizant.appointmentservice.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignClientInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate)
    {
        ServletRequestAttributes attributes=(ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        if(attributes!=null)
        {
            HttpServletRequest request=attributes.getRequest();
            String header=request.getHeader("Authorization");

            if(header!=null)
            {
                requestTemplate.header("Authorization",header);
            }
        }
    }
}

