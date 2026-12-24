package com.lifeos.dto;

import java.util.Set;

import com.lifeos.enums.PartyRole;
import com.lifeos.enums.PartyType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePartyRequest(
		@NotNull(message = "Workspace is required")
		Long workspaceId,

		@NotBlank(message = "Name is required")
		@Size(max = 200)
		String name,

		@NotNull(message = "Type is required")
		PartyType type,

		Set<@NotNull PartyRole> roles,

		@Email(message = "Invalid email")
		@Size(max = 255)
		String email,

		@Size(max = 50)
		String phone,

		@Size(max = 4000)
		String notes) {
}
