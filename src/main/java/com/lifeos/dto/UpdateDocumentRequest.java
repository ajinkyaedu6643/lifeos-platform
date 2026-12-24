package com.lifeos.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateDocumentRequest(
		@NotBlank(message = "Title is required")
		@Size(max = 200)
		String title,

		@Size(max = 2000)
		String description,

		Set<@NotNull Long> tagIds) {
}
