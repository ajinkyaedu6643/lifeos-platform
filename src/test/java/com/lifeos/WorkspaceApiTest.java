package com.lifeos;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WorkspaceApiTest extends ApiTest {

	long alice;
	long bob;
	long carol;
	long workspace;
	String path;

	@BeforeEach
	void setUp() throws Exception {
		alice = register("alice");
		bob = register("bob");
		carol = register("carol");
		workspace = createWorkspace("alice");
		path = "/api/workspaces/" + workspace;
	}

	@Test
	void makesTheCreatorTheOwner() throws Exception {
		get("alice", path)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ownerId").value(alice))
				.andExpect(jsonPath("$.myRole").value("OWNER"));
	}

	@Test
	void hidesWorkspacesFromNonMembersIncludingPlatformAdmins() throws Exception {
		long bobsWorkspace = createWorkspace("bob");

		get("alice", "/api/workspaces/" + bobsWorkspace).andExpect(status().isNotFound());
		get("alice", "/api/workspaces/" + bobsWorkspace + "/timeline").andExpect(status().isNotFound());
		get("alice", "/api/workspaces").andExpect(jsonPath("$[*].id", contains((int) workspace)));
	}

	@Test
	void letsAdminsButNotMembersChangeTheWorkspace() throws Exception {
		addMember("alice", workspace, "bob", "ADMIN");
		addMember("bob", workspace, "carol", "MEMBER");
		String update = "{\"name\": \"Farm\", \"type\": \"FARM\"}";

		put("carol", path, update).andExpect(status().isForbidden());
		put("bob", path, update).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Farm"));
	}

	@Test
	void stopsAdminsFromEscalating() throws Exception {
		addMember("alice", workspace, "bob", "ADMIN");
		addMember("alice", workspace, "carol", "ADMIN");
		register("dave");

		post("bob", path + "/members", "{\"username\": \"dave\", \"role\": \"ADMIN\"}")
				.andExpect(status().isForbidden());
		put("bob", path + "/members/" + bob, "{\"role\": \"OWNER\"}").andExpect(status().isForbidden());
		put("bob", path + "/members/" + alice, "{\"role\": \"VIEWER\"}").andExpect(status().isBadRequest());
		delete("bob", path + "/members/" + carol).andExpect(status().isForbidden());
		delete("bob", path + "/members/" + alice).andExpect(status().isBadRequest());
	}

	@Test
	void managesMembers() throws Exception {
		addMember("alice", workspace, "bob", "VIEWER");
		post("alice", path + "/members", "{\"username\": \"bob\", \"role\": \"MEMBER\"}")
				.andExpect(status().isConflict());
		post("alice", path + "/members", "{\"username\": \"nobody\", \"role\": \"MEMBER\"}")
				.andExpect(status().isNotFound());
		put("alice", path + "/members/" + bob, "{\"role\": \"MEMBER\"}").andExpect(status().isOk());
		get("bob", path + "/members")
				.andExpect(jsonPath("$[*].username", contains("alice", "bob")))
				.andExpect(jsonPath("$[*].role", contains("OWNER", "MEMBER")));

		delete("bob", path + "/members/" + bob).andExpect(status().isNoContent());
		get("bob", path).andExpect(status().isNotFound());
		delete("alice", path + "/members/" + alice).andExpect(status().isBadRequest());
	}

	@Test
	void recordsATimelineNewestFirst() throws Exception {
		addMember("alice", workspace, "bob", "MEMBER");
		long party = createParty("bob", workspace, "Dr Rao");
		delete("bob", "/api/parties/" + party).andExpect(status().isNoContent());

		get("alice", path + "/timeline?size=3")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].eventType",
						contains("PARTY_DELETED", "PARTY_CREATED", "MEMBER_ADDED")))
				.andExpect(jsonPath("$.content[*].actor", contains("bob", "bob", "alice")))
				.andExpect(jsonPath("$.page.totalElements").value(4));
	}

}
