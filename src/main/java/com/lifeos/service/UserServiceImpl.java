package com.lifeos.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lifeos.dto.ChangePasswordRequest;
import com.lifeos.dto.CreateUserRequest;
import com.lifeos.dto.UserResponse;
import com.lifeos.entity.User;
import com.lifeos.enums.Role;
import com.lifeos.exception.ConflictException;
import com.lifeos.exception.InvalidRequestException;
import com.lifeos.exception.ResourceNotFoundException;
import com.lifeos.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

	private static final int BCRYPT_MAX_BYTES = 72;

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	/** The first account on a new installation runs it. Everyone after that starts as a member. */
	@Override
	@Transactional
	public UserResponse createUser(CreateUserRequest request) {
		if (userRepository.existsByUsernameIgnoreCase(request.username())) {
			throw new ConflictException("Username is already taken");
		}
		if (userRepository.existsByEmailIgnoreCase(request.email())) {
			throw new ConflictException("Email is already registered");
		}

		User user = new User();
		user.setUsername(request.username());
		user.setEmail(request.email().toLowerCase(Locale.ROOT));
		user.setPassword(encode(request.password()));
		user.setRole(userRepository.count() == 0 ? Role.SUPER_ADMIN : Role.MEMBER);
		return UserResponse.from(userRepository.save(user));
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserResponse> getAllUsers() {
		return userRepository.findAll(Sort.by("id")).stream().map(UserResponse::from).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public UserResponse getUser(Long userId) {
		return UserResponse.from(find(userId));
	}

	@Override
	@Transactional
	public void changePassword(Long userId, ChangePasswordRequest request) {
		User user = find(userId);
		if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
			throw new InvalidRequestException("Current password is wrong");
		}
		user.setPassword(encode(request.newPassword()));
	}

	/** Nobody can change their own role, so there is always at least one SUPER_ADMIN left. */
	@Override
	@Transactional
	public UserResponse changeRole(Long actingUserId, Long userId, Role role) {
		if (actingUserId.equals(userId)) {
			throw new InvalidRequestException("You cannot change your own role");
		}
		User user = find(userId);
		user.setRole(role);
		return UserResponse.from(user);
	}

	private User find(Long userId) {
		return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"));
	}

	private String encode(String password) {
		if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
			throw new InvalidRequestException("Password must be at most " + BCRYPT_MAX_BYTES + " bytes");
		}
		return passwordEncoder.encode(password);
	}

}
