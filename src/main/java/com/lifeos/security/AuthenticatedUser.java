package com.lifeos.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.lifeos.entity.User;

/** The signed-in user. Controllers receive it through {@code @AuthenticationPrincipal}. */
public class AuthenticatedUser extends org.springframework.security.core.userdetails.User {

	private static final long serialVersionUID = 1L;

	private final Long id;

	public AuthenticatedUser(User user) {
		super(user.getUsername(), user.getPassword(),
				List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
		this.id = user.getId();
	}

	public Long getId() {
		return id;
	}

}
