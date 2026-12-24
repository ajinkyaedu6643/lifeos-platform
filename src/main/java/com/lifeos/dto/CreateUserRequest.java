package com.lifeos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
		@NotBlank(message = "Username is required")
		@Pattern(regexp = "[A-Za-z0-9._-]{3,50}",
				message = "Username must be 3 to 50 letters, digits, dots, dashes or underscores")
		String username,

		@Email(message = "Invalid email")
		@NotBlank(message = "Email is required")
		@Size(max = 255)
		String email,

		@NotBlank(message = "Password is required")
		@Size(min = 8, message = "Password must have at least 8 characters")
		String password) {
}
