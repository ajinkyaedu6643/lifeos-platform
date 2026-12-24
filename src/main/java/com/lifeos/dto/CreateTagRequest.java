package com.lifeos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTagRequest(
		@NotNull(message = "Workspace is required")
		Long workspaceId,

		@NotBlank(message = "Name is required")
		@Size(max = 50)
		String name,

		@Size(max = 255)
		String description,

		@Pattern(regexp = "#[0-9A-Fa-f]{6}", message = "Color must look like #1A2B3C")
		String color) {
}
