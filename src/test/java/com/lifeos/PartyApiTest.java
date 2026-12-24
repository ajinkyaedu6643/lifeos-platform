package com.lifeos;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PartyApiTest extends ApiTest {

	long workspace;

	@BeforeEach
	void setUp() throws Exception {
		register("alice");
		register("bob");
		workspace = createWorkspace("alice");
	}

	@Test
	void keepsNameAndNotesApart() throws Exception {
		long party = createParty("alice", workspace, "Dr Rao");

		get("alice", "/api/parties/" + party)
				.andExpect(jsonPath("$.name").value("Dr Rao"))
				.andExpect(jsonPath("$.notes").value("Cardiologist"))
				.andExpect(jsonPath("$.roles", contains("DOCTOR")));
	}

	@Test
	void updatesAParty() throws Exception {
		long party = createParty("alice", workspace, "Dr Rao");

		put("alice", "/api/parties/" + party, """
				{"name": "City Bank", "type": "ORGANIZATION", "roles": ["BANK"]}
				""").andExpect(status().isOk());

		get("alice", "/api/parties/" + party)
				.andExpect(jsonPath("$.name").value("City Bank"))
				.andExpect(jsonPath("$.roles", contains("BANK")))
				.andExpect(jsonPath("$.notes").isEmpty());
	}

	@Test
	void searchesOnlyTheUsersOwnWorkspaces() throws Exception {
		createParty("alice", workspace, "Zed 100%");
		createParty("alice", workspace, "Anna");
		createParty("bob", createWorkspace("bob"), "Anna of Bob");

		get("alice", "/api/parties").andExpect(jsonPath("$.content[*].name", contains("Anna", "Zed 100%")));
		get("alice", "/api/parties?q=ANN").andExpect(jsonPath("$.content[*].name", contains("Anna")));
		get("alice", "/api/parties?q=0%").andExpect(jsonPath("$.content[*].name", contains("Zed 100%")));
		get("alice", "/api/parties?role=BANK").andExpect(jsonPath("$.content").isEmpty());
		get("alice", "/api/parties?role=DOCTOR&type=INDIVIDUAL&size=1&workspaceId=" + workspace)
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.page.totalElements").value(2));
		get("bob", "/api/parties?workspaceId=" + workspace).andExpect(status().isNotFound());
		get("alice", "/api/parties?type=NOPE").andExpect(status().isBadRequest());
	}

	@Test
	void protectsPartiesByWorkspaceRole() throws Exception {
		long party = createParty("alice", workspace, "Dr Rao");
		String path = "/api/parties/" + party;
		String update = "{\"name\": \"X\", \"type\": \"INDIVIDUAL\"}";

		get("bob", path).andExpect(status().isNotFound());
		put("bob", path, update).andExpect(status().isNotFound());
		delete("bob", path).andExpect(status().isNotFound());

		addMember("alice", workspace, "bob", "VIEWER");
		get("bob", path).andExpect(status().isOk());
		put("bob", path, update).andExpect(status().isForbidden());
		delete("bob", path).andExpect(status().isForbidden());
	}

	@Test
	void reportsWhichFieldsAreInvalid() throws Exception {
		post("alice", "/api/parties", "{\"email\": \"nope\"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.workspaceId").value("Workspace is required"))
				.andExpect(jsonPath("$.errors.name").value("Name is required"))
				.andExpect(jsonPath("$.errors.email").value("Invalid email"));
	}

}
