package com.example.springboot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test") // usa o H2 em memoria (application-test.properties)
class SpringbootApplicationTests {

	@Test
	void contextLoads() {
	}

}
