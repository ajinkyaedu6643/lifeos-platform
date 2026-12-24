package com.lifeos.dto;

import java.time.LocalDateTime;

import com.lifeos.entity.User;
import com.lifeos.enums.Role;

public record UserResponse(
		Long id,
		String username,
		String email,
		Role role,
		LocalDateTime createdAt) {

	public static UserResponse from(User user) {
		return new UserResponse(
				user.getId(),
				user.getUsername(),
				user.getEmail(),
				user.getRole(),
				user.getCreatedAt());
	}

}
