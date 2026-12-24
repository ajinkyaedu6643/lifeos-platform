package com.lifeos.dto;

import com.lifeos.enums.WorkspaceType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateWorkspaceRequest(
		@NotBlank(message = "Name is required")
		@Size(max = 120)
		String name,

		@Size(max = 2000)
		String description,

		@NotNull(message = "Type is required")
		WorkspaceType type) {
}
