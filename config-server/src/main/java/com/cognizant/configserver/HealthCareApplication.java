package com.cognizant.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer; // Ensure this is imported

@SpringBootApplication
@EnableConfigServer // This is the crucial annotation
public class HealthCareApplication {
	public static void main(String[] args) {
		SpringApplication.run(HealthCareApplication.class, args);
	}
}