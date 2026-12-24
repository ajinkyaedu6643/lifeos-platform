package com.lifeos.dto;

import java.util.Set;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** The form fields sent next to the file. The title defaults to the file name. */
public record CreateDocumentRequest(
		@NotNull(message = "Workspace is required")
		Long workspaceId,

		@Size(max = 200)
		String title,

		@Size(max = 2000)
		String description,

		Long uploadedByPartyId,

		Set<@NotNull Long> tagIds) {
}
