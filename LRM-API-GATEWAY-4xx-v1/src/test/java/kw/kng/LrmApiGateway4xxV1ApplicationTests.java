package kw.kng;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
	    "eureka.client.enabled=false",
	    "eureka.client.register-with-eureka=false",
	    "eureka.client.fetch-registry=false",
	    "spring.cloud.service-registry.auto-registration.enabled=false"
	})
@ActiveProfiles("prod")
class LrmApiGateway4xxV1ApplicationTests {

	@Test
	void contextLoads() {
	}

}
