package com.cognizant.treatmentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class TreatmentServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TreatmentServiceApplication.class, args);
	}

}
