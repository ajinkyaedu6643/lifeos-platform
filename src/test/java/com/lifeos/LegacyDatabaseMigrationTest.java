package com.lifeos;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;

/** Upgrades a database that Hibernate created before the project used Flyway. */
class LegacyDatabaseMigrationTest {

	@Test
	void upgradesExistingData() throws Exception {
		try (EmbeddedPostgres postgres = EmbeddedPostgres.start()) {
			var dataSource = postgres.getPostgresDatabase();
			new ResourceDatabasePopulator(new ClassPathResource("legacy-database.sql")).execute(dataSource);

			Flyway.configure().dataSource(dataSource)
					.baselineOnMigrate(true).baselineVersion("0")
					.load().migrate();

			JdbcTemplate jdbc = new JdbcTemplate(dataSource);
			String password = jdbc.queryForObject("select password from users where username = 'alice'", String.class);
			assertThat(password).startsWith("{bcrypt}");
			assertThat(PasswordEncoderFactories.createDelegatingPasswordEncoder().matches("plain-secret", password))
					.isTrue();
			assertThat(jdbc.queryForObject("select owner_id from workspaces", Long.class)).isEqualTo(1);
			assertThat(jdbc.queryForList("select name from parties order by id", String.class))
					.containsExactly("cardiologist", "Unnamed party");
		}
	}

}
