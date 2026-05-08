package com.cognizant.healthCare;

import com.cognizant.configserver.HealthCareApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
		classes = HealthCareApplication.class,
		properties = "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration")
class HealthCareApplicationTests {

	@Test
	void contextLoads() {
	}

}
