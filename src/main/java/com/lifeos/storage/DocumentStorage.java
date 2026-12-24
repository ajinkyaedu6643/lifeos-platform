package com.lifeos.storage;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.core.io.Resource;

/** Holds document contents. Implement this to move the vault to, say, S3. */
public interface DocumentStorage {

	StoredFile store(Long workspaceId, InputStream content) throws IOException;

	Resource load(String path);

	void delete(String path) throws IOException;

	record StoredFile(String path, long size, String checksum) {
	}

}
