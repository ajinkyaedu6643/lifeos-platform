package com.lifeos.dto;

import com.lifeos.enums.Role;

import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(
		@NotNull(message = "Role is required") Role role) {
}
