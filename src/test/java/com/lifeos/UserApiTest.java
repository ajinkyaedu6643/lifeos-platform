package com.lifeos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class UserApiTest extends ApiTest {

	@Test
	void hashesPasswordsAndNeverReturnsThem() throws Exception {
		post(null, "/api/users", """
				{"username": "alice", "email": "Alice@Example.com", "password": "correct horse"}
				""")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("alice@example.com"))
				.andExpect(jsonPath("$.password").doesNotExist());

		assertThat(jdbc.queryForObject("select password from users", String.class)).startsWith("{bcrypt}");
	}

	@Test
	void makesOnlyTheFirstUserSuperAdminWhateverRoleIsRequested() throws Exception {
		register("alice");
		post(null, "/api/users", """
				{"username": "mallory", "email": "m@example.com", "password": "correct horse", "role": "SUPER_ADMIN"}
				""")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("MEMBER"));

		get("alice", "/api/users/me").andExpect(jsonPath("$.role").value("SUPER_ADMIN"));
	}

	@Test
	void rejectsInvalidAndDuplicateRegistrations() throws Exception {
		register("alice");

		post(null, "/api/users", """
				{"username": "a:b", "email": "nope", "password": "short"}
				""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.username").exists())
				.andExpect(jsonPath("$.errors.email").value("Invalid email"))
				.andExpect(jsonPath("$.errors.password").exists());
		post(null, "/api/users", """
				{"username": "ALICE", "email": "other@example.com", "password": "correct horse"}
				""").andExpect(status().isConflict());
		post(null, "/api/users", """
				{"username": "bob", "email": "ALICE@example.com", "password": "correct horse"}
				""").andExpect(status().isConflict());
		post(null, "/api/users", """
				{"username": "bob", "email": "bob@example.com", "password": "%s"}
				""".formatted("é".repeat(40))).andExpect(status().isBadRequest());
	}

	@Test
	void requiresValidCredentialsWithoutPromptingTheBrowser() throws Exception {
		register("alice");

		get(null, "/api/workspaces")
				.andExpect(status().isUnauthorized())
				.andExpect(header().doesNotExist("WWW-Authenticate"))
				.andExpect(jsonPath("$.status").value(401));
		getWithPassword("alice", "wrong", "/api/workspaces")
				.andExpect(status().isUnauthorized())
				.andExpect(header().doesNotExist("WWW-Authenticate"));
	}

	@Test
	void limitsUserAdministrationToAdministrators() throws Exception {
		long alice = register("alice");
		long bob = register("bob");
		String makeAdmin = "{\"role\": \"ADMIN\"}";

		get("bob", "/api/users").andExpect(status().isForbidden());
		put("bob", "/api/users/" + bob + "/role", makeAdmin).andExpect(status().isForbidden());

		put("alice", "/api/users/" + bob + "/role", makeAdmin).andExpect(status().isOk());
		get("bob", "/api/users").andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
		put("bob", "/api/users/" + bob + "/role", "{\"role\": \"SUPER_ADMIN\"}").andExpect(status().isForbidden());
		put("alice", "/api/users/" + alice + "/role", makeAdmin).andExpect(status().isBadRequest());
	}

	@Test
	void keepsViewerAccountsReadOnly() throws Exception {
		register("alice");
		long bob = register("bob");
		put("alice", "/api/users/" + bob + "/role", "{\"role\": \"VIEWER\"}").andExpect(status().isOk());

		get("bob", "/api/workspaces").andExpect(status().isOk());
		post("bob", "/api/workspaces", "{\"name\": \"Home\", \"type\": \"FAMILY\"}")
				.andExpect(status().isForbidden());
	}

	@Test
	void changesPassword() throws Exception {
		register("alice");

		put("alice", "/api/users/me/password", """
				{"currentPassword": "wrong", "newPassword": "battery staple"}
				""").andExpect(status().isBadRequest());
		put("alice", "/api/users/me/password", """
				{"currentPassword": "correct horse", "newPassword": "battery staple"}
				""").andExpect(status().isNoContent());

		get("alice", "/api/users/me").andExpect(status().isUnauthorized());
		getWithPassword("alice", "battery staple", "/api/users/me").andExpect(status().isOk());
	}

	@Test
	void publishesApiDocumentation() throws Exception {
		get(null, "/v3/api-docs")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/documents'].post").exists());
	}

}
