package com.mustafaemreucakli.ledger;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class DatabaseSmokeTests extends AbstractIntegrationTest {
	@Test
	void flywayAppliesBaselineMigration(@Autowired JdbcClient jdbcClient) {
		Boolean success = jdbcClient
			.sql("select success from flyway_schema_history where version = '1'")
			.query(Boolean.class)
			.single();

		assertThat(success).isTrue();
	}
}
