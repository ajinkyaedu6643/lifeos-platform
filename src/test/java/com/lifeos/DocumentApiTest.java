package com.lifeos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class DocumentApiTest extends ApiTest {

	static final MockMultipartFile FILE =
			new MockMultipartFile("file", "../../etc/policy.txt", "text/plain", "hello".getBytes());

	long workspace;

	@BeforeEach
	void setUp() throws Exception {
		for (Path file : storedFiles()) {
			Files.delete(file);
		}
		register("alice");
		register("bob");
		workspace = createWorkspace("alice");
	}

	@Test
	void storesAndReturnsAFile() throws Exception {
		long party = createParty("alice", workspace, "Dr Rao");
		long tag = createTag("alice", workspace, "Insurance");

		long document = createdId(upload("alice", workspace, FILE,
				"title", "Policy", "uploadedByPartyId", "" + party, "tagIds", "" + tag)
				.andExpect(jsonPath("$.originalFilename").value("policy.txt"))
				.andExpect(jsonPath("$.fileSize").value(5))
				.andExpect(jsonPath("$.checksum")
						.value("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824"))
				.andExpect(jsonPath("$.uploadedByPartyId").value(party))
				.andExpect(jsonPath("$.tags[*].name", contains("Insurance")))
				.andExpect(jsonPath("$.storagePath").doesNotExist()));

		get("alice", "/api/documents/" + document + "/content")
				.andExpect(status().isOk())
				.andExpect(content().string("hello"))
				.andExpect(header().string("Content-Disposition", startsWith("attachment")))
				.andExpect(header().string("X-Content-Type-Options", "nosniff"));
		assertThat(storedFiles()).singleElement()
				.satisfies(file -> assertThat(file.getParent()).isEqualTo(storageRoot.resolve("" + workspace)));
	}

	@Test
	void searchesByTextAndTag() throws Exception {
		long tag = createTag("alice", workspace, "Insurance");
		createdId(upload("alice", workspace, FILE, "title", "Policy", "tagIds", "" + tag));
		createdId(upload("alice", workspace, FILE, "title", "Receipt"));

		get("alice", "/api/documents").andExpect(jsonPath("$.content[*].title", contains("Receipt", "Policy")));
		get("alice", "/api/documents?q=rece").andExpect(jsonPath("$.content[*].title", contains("Receipt")));
		get("alice", "/api/documents?tagId=" + tag)
				.andExpect(jsonPath("$.content[*].title", contains("Policy")));
		get("bob", "/api/documents").andExpect(jsonPath("$.content").isEmpty());
	}

	@Test
	void protectsDocumentsByWorkspaceRole() throws Exception {
		long document = createdId(upload("alice", workspace, FILE));
		String path = "/api/documents/" + document;

		get("bob", path).andExpect(status().isNotFound());
		get("bob", path + "/content").andExpect(status().isNotFound());
		upload("bob", workspace, FILE).andExpect(status().isNotFound());

		addMember("alice", workspace, "bob", "VIEWER");
		get("bob", path + "/content").andExpect(status().isOk());
		upload("bob", workspace, FILE).andExpect(status().isForbidden());
		put("bob", path, "{\"title\": \"X\"}").andExpect(status().isForbidden());
		delete("bob", path).andExpect(status().isForbidden());
		assertThat(storedFiles()).hasSize(1);
	}

	@Test
	void rejectsReferencesToAnotherWorkspace() throws Exception {
		long other = createWorkspace("bob");
		long party = createParty("bob", other, "Private");
		long tag = createTag("bob", other, "Private");

		upload("alice", workspace, FILE, "uploadedByPartyId", "" + party).andExpect(status().isBadRequest());
		upload("alice", workspace, FILE, "tagIds", "" + tag).andExpect(status().isBadRequest());
		upload("alice", workspace, new MockMultipartFile("file", new byte[0])).andExpect(status().isBadRequest());
		assertThat(storedFiles()).isEmpty();
	}

	@Test
	void removesTheFileWhenSavingFails() throws Exception {
		jdbc.execute("alter table timeline_events add constraint fail_upload "
				+ "check (event_type <> 'DOCUMENT_UPLOADED')");
		try {
			upload("alice", workspace, FILE).andExpect(status().isConflict());
		} finally {
			jdbc.execute("alter table timeline_events drop constraint fail_upload");
		}

		assertThat(storedFiles()).isEmpty();
	}

	@Test
	void deletesTheFileWithTheDocument() throws Exception {
		long document = createdId(upload("alice", workspace, FILE));

		delete("alice", "/api/documents/" + document).andExpect(status().isNoContent());

		get("alice", "/api/documents/" + document).andExpect(status().isNotFound());
		assertThat(storedFiles()).isEmpty();
	}

	@Test
	void keepsDocumentsWhenTheirPartyOrTagIsDeleted() throws Exception {
		long party = createParty("alice", workspace, "Dr Rao");
		long tag = createTag("alice", workspace, "Insurance");
		long document = createdId(upload("alice", workspace, FILE,
				"uploadedByPartyId", "" + party, "tagIds", "" + tag));

		delete("alice", "/api/parties/" + party).andExpect(status().isNoContent());
		delete("alice", "/api/tags/" + tag).andExpect(status().isNoContent());

		get("alice", "/api/documents/" + document)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.uploadedByPartyId").isEmpty())
				.andExpect(jsonPath("$.tags").isEmpty());
	}

	@Test
	void updatesDetailsAndTags() throws Exception {
		long tag = createTag("alice", workspace, "Insurance");
		long document = createdId(upload("alice", workspace, FILE));

		put("alice", "/api/documents/" + document, """
				{"title": "Policy 2026", "tagIds": [%d]}
				""".formatted(tag))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Policy 2026"))
				.andExpect(jsonPath("$.tags[*].name", contains("Insurance")));
	}

	private static List<Path> storedFiles() throws IOException {
		Files.createDirectories(storageRoot);
		try (Stream<Path> paths = Files.walk(storageRoot)) {
			return paths.filter(Files::isRegularFile).toList();
		}
	}

}
