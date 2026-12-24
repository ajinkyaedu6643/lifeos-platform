package com.lifeos;

import org.springframework.boot.SpringApplication;

/**
 * Runs the application on a temporary database that is discarded when it stops:
 * {@code ./mvnw spring-boot:test-run}
 */
public class TestLifeosApplication {

	public static void main(String[] args) {
		System.setProperty("lifeos.storage.root", "target/demo-documents");
		SpringApplication.from(LifeosApplication::main).with(TestDatabase.class).run(args);
	}

}
