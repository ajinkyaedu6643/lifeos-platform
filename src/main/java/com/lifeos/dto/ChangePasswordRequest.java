package com.lifeos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
		@NotBlank(message = "Current password is required")
		String currentPassword,

		@NotBlank(message = "Password is required")
		@Size(min = 8, message = "Password must have at least 8 characters")
		String newPassword) {
}
