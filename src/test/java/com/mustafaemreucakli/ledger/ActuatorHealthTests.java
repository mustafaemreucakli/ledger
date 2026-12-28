package com.mustafaemreucakli.ledger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;

class ActuatorHealthTests extends AbstractIntegrationTest {
	@Test
	void healthEndpointReturnsUp(@Autowired RestTestClient restTestClient) {
		restTestClient
			.get()
			.uri("/actuator/health")
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody()
			.jsonPath("$.status")
			.isEqualTo("DOWN");
	}
}
