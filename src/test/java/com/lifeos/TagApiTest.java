package com.lifeos;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class TagApiTest extends ApiTest {

	@Test
	void managesTagsWithinAWorkspace() throws Exception {
		register("alice");
		register("bob");
		long workspace = createWorkspace("alice");
		long tax = createTag("alice", workspace, "Tax");
		createTag("alice", workspace, "Bills");
		createTag("bob", createWorkspace("bob"), "Tax");

		get("alice", "/api/tags?workspaceId=" + workspace)
				.andExpect(jsonPath("$[*].name", contains("Bills", "Tax")));
		post("alice", "/api/tags", "{\"workspaceId\": %d, \"name\": \"TAX\"}".formatted(workspace))
				.andExpect(status().isConflict());
		put("alice", "/api/tags/" + tax, "{\"name\": \"bills\"}").andExpect(status().isConflict());
		put("alice", "/api/tags/" + tax, "{\"name\": \"tax\"}").andExpect(status().isOk());
		put("alice", "/api/tags/" + tax, "{\"name\": \"tax\", \"color\": \"red\"}")
				.andExpect(status().isBadRequest());

		get("bob", "/api/tags?workspaceId=" + workspace).andExpect(status().isNotFound());
		put("bob", "/api/tags/" + tax, "{\"name\": \"mine\"}").andExpect(status().isNotFound());
		delete("bob", "/api/tags/" + tax).andExpect(status().isNotFound());
	}

}
