package com.lifeos.dto;

import com.lifeos.enums.WorkspaceRole;

import jakarta.validation.constraints.NotNull;

public record ChangeMemberRoleRequest(
		@NotNull(message = "Role is required") WorkspaceRole role) {
}
