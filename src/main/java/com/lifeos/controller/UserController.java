package com.lifeos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.lifeos.dto.ChangePasswordRequest;
import com.lifeos.dto.ChangeRoleRequest;
import com.lifeos.dto.CreateUserRequest;
import com.lifeos.dto.UserResponse;
import com.lifeos.security.AuthenticatedUser;
import com.lifeos.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
		return userService.createUser(request);
	}

	@GetMapping
	public List<UserResponse> getUsers() {
		return userService.getAllUsers();
	}

	@GetMapping("/me")
	public UserResponse getCurrentUser(@AuthenticationPrincipal AuthenticatedUser user) {
		return userService.getUser(user.getId());
	}

	@PutMapping("/me/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void changePassword(@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody ChangePasswordRequest request) {
		userService.changePassword(user.getId(), request);
	}

	@PutMapping("/{userId}/role")
	public UserResponse changeRole(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long userId,
			@Valid @RequestBody ChangeRoleRequest request) {
		return userService.changeRole(user.getId(), userId, request.role());
	}

}
