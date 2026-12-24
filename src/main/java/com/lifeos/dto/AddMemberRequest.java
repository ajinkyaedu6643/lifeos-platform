package com.lifeos.dto;

import com.lifeos.enums.WorkspaceRole;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddMemberRequest(
		@NotBlank(message = "Username is required") String username,
		@NotNull(message = "Role is required") WorkspaceRole role) {
}
