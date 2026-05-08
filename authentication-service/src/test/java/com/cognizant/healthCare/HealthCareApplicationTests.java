package com.cognizant.healthCare;

import com.cognizant.authenticationservice.AuthenticationServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
		classes = AuthenticationServiceApplication.class,
		properties = "eureka.client.enabled=false")
class HealthCareApplicationTests {

	@Test
	void contextLoads() {
	}

}
