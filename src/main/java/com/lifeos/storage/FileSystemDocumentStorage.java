package com.lifeos.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/** Names files itself, so nothing a client sends can influence where a file is written. */
@Component
public class FileSystemDocumentStorage implements DocumentStorage {

	private final Path root;

	public FileSystemDocumentStorage(@Value("${lifeos.storage.root}") Path root) {
		this.root = root.toAbsolutePath().normalize();
	}

	@Override
	public StoredFile store(Long workspaceId, InputStream content) throws IOException {
		String path = workspaceId + "/" + UUID.randomUUID();
		Path target = root.resolve(path);
		Files.createDirectories(target.getParent());

		MessageDigest digest = sha256();
		try (InputStream digesting = new DigestInputStream(content, digest)) {
			long size = Files.copy(digesting, target);
			return new StoredFile(path, size, HexFormat.of().formatHex(digest.digest()));
		} catch (IOException exception) {
			Files.deleteIfExists(target);
			throw exception;
		}
	}

	@Override
	public Resource load(String path) {
		return new FileSystemResource(root.resolve(path));
	}

	@Override
	public void delete(String path) throws IOException {
		Files.deleteIfExists(root.resolve(path));
	}

	private static MessageDigest sha256() {
		try {
			return MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("Every Java platform must support SHA-256", exception);
		}
	}

}
