package com.lifeos;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

/** Drives the whole application over HTTP. Every test starts with an empty database. */
@SpringBootTest(properties = "lifeos.storage.root=target/test-documents")
@AutoConfigureMockMvc
@Import(TestDatabase.class)
@ActiveProfiles("test")
abstract class ApiTest {

	static final String PASSWORD = "correct horse";

	static final Path storageRoot = Path.of("target", "test-documents").toAbsolutePath();

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@BeforeEach
	void emptyDatabase() {
		jdbc.execute("truncate users, workspaces, workspace_members, parties, documents, tags, timeline_events "
				+ "restart identity cascade");
	}

	/** Sends a request, signed in as the user unless the username is null. */
	ResultActions send(HttpMethod method, String username, String path, String json) throws Exception {
		MockHttpServletRequestBuilder request = request(method, path);
		if (username != null) {
			request.with(httpBasic(username, PASSWORD));
		}
		if (json != null) {
			request.contentType(MediaType.APPLICATION_JSON).content(json);
		}
		return mvc.perform(request);
	}

	ResultActions get(String username, String path) throws Exception {
		return send(HttpMethod.GET, username, path, null);
	}

	ResultActions getWithPassword(String username, String password, String path) throws Exception {
		return mvc.perform(request(HttpMethod.GET, path).with(httpBasic(username, password)));
	}

	ResultActions post(String username, String path, String json) throws Exception {
		return send(HttpMethod.POST, username, path, json);
	}

	ResultActions put(String username, String path, String json) throws Exception {
		return send(HttpMethod.PUT, username, path, json);
	}

	ResultActions delete(String username, String path) throws Exception {
		return send(HttpMethod.DELETE, username, path, null);
	}

	long register(String username) throws Exception {
		return createdId(post(null, "/api/users", """
				{"username": "%s", "email": "%s@example.com", "password": "%s"}
				""".formatted(username, username, PASSWORD)));
	}

	long createWorkspace(String username) throws Exception {
		return createdId(post(username, "/api/workspaces", """
				{"name": "Home", "type": "FAMILY"}
				"""));
	}

	void addMember(String actor, long workspaceId, String username, String role) throws Exception {
		post(actor, "/api/workspaces/" + workspaceId + "/members", """
				{"username": "%s", "role": "%s"}
				""".formatted(username, role)).andExpect(status().isCreated());
	}

	long createParty(String username, long workspaceId, String name) throws Exception {
		return createdId(post(username, "/api/parties", """
				{"workspaceId": %d, "name": "%s", "type": "INDIVIDUAL", "roles": ["DOCTOR"], "notes": "Cardiologist"}
				""".formatted(workspaceId, name)));
	}

	long createTag(String username, long workspaceId, String name) throws Exception {
		return createdId(post(username, "/api/tags", """
				{"workspaceId": %d, "name": "%s", "color": "#1A2B3C"}
				""".formatted(workspaceId, name)));
	}

	ResultActions upload(String username, long workspaceId, MockMultipartFile file, String... params)
			throws Exception {
		var request = multipart("/api/documents").file(file);
		request.param("workspaceId", String.valueOf(workspaceId)).with(httpBasic(username, PASSWORD));
		for (int i = 0; i < params.length; i += 2) {
			request.param(params[i], params[i + 1]);
		}
		return mvc.perform(request);
	}

	long createdId(ResultActions result) throws Exception {
		String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return ((Number) JsonPath.read(body, "$.id")).longValue();
	}

}
