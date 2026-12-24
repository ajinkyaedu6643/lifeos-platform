package com.lifeos.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.DispatcherType;

/**
 * Decides what an account may do on the platform. What a user may do inside a workspace
 * depends on their membership, and is decided by {@code WorkspaceAccessService}.
 */
@Configuration
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
			ProblemDetailSecurityHandler problemDetailHandler) throws Exception {
		http
				// Safe without CSRF tokens: there is no session or cookie, and browsers
				// are never asked to remember the credentials
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						.requestMatchers(HttpMethod.POST, "/api/users").permitAll()
						.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
						.requestMatchers("/api/users/me/**").authenticated()
						.requestMatchers(HttpMethod.GET, "/api/users").hasAnyRole("SUPER_ADMIN", "ADMIN")
						.requestMatchers("/api/users/**").hasRole("SUPER_ADMIN")
						.requestMatchers(HttpMethod.GET, "/**").authenticated()
						// VIEWER accounts are read-only across the platform
						.anyRequest().hasAnyRole("SUPER_ADMIN", "ADMIN", "MEMBER"))
				.httpBasic(basic -> basic.authenticationEntryPoint(problemDetailHandler))
				.exceptionHandling(errors -> errors
						.authenticationEntryPoint(problemDetailHandler)
						.accessDeniedHandler(problemDetailHandler));
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

}
