package com.lifeos.service;

import java.util.List;

import com.lifeos.dto.ChangePasswordRequest;
import com.lifeos.dto.CreateUserRequest;
import com.lifeos.dto.UserResponse;
import com.lifeos.enums.Role;

public interface UserService {

	UserResponse createUser(CreateUserRequest request);

	List<UserResponse> getAllUsers();

	UserResponse getUser(Long userId);

	void changePassword(Long userId, ChangePasswordRequest request);

	UserResponse changeRole(Long actingUserId, Long userId, Role role);

}
