package com.lifeos.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.lifeos.dto.CreatePartyRequest;
import com.lifeos.dto.PartyResponse;
import com.lifeos.dto.UpdatePartyRequest;
import com.lifeos.enums.PartyRole;
import com.lifeos.enums.PartyType;
import com.lifeos.security.AuthenticatedUser;
import com.lifeos.service.PartyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/parties")
public class PartyController {

	private final PartyService partyService;

	public PartyController(PartyService partyService) {
		this.partyService = partyService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PartyResponse createParty(@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody CreatePartyRequest request) {
		return partyService.createParty(user.getId(), request);
	}

	@GetMapping
	public Page<PartyResponse> searchParties(@AuthenticationPrincipal AuthenticatedUser user,
			@RequestParam(required = false) Long workspaceId,
			@RequestParam(required = false) PartyType type,
			@RequestParam(required = false) PartyRole role,
			@RequestParam(name = "q", required = false) String query,
			@ParameterObject Pageable pageable) {
		return partyService.searchParties(user.getId(), workspaceId, type, role, query, pageable);
	}

	@GetMapping("/{partyId}")
	public PartyResponse getParty(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long partyId) {
		return partyService.getParty(user.getId(), partyId);
	}

	@PutMapping("/{partyId}")
	public PartyResponse updateParty(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long partyId,
			@Valid @RequestBody UpdatePartyRequest request) {
		return partyService.updateParty(user.getId(), partyId, request);
	}

	@DeleteMapping("/{partyId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteParty(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long partyId) {
		partyService.deleteParty(user.getId(), partyId);
	}

}
