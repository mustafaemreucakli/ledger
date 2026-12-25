package com.mustafaemreucakli.ledger;

import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.io.FileSystemResource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.Assert;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

	@ServiceConnection
	private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(composePostgresImage());

	static {
		POSTGRES.start();
	}

	private static String composePostgresImage() {
		YamlPropertiesFactoryBean compose = new YamlPropertiesFactoryBean();
		compose.setResources(new FileSystemResource("compose.yaml"));
		String image = compose.getObject().getProperty("services.postgres.image");
		Assert.hasText(image, "services.postgres.image must be defined in compose.yaml");
		return image;
	}
}
