package com.lifeos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateTagRequest(
		@NotBlank(message = "Name is required")
		@Size(max = 50)
		String name,

		@Size(max = 255)
		String description,

		@Pattern(regexp = "#[0-9A-Fa-f]{6}", message = "Color must look like #1A2B3C")
		String color) {
}
