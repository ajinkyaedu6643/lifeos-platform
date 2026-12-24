package com.lifeos.dto;

import java.time.LocalDateTime;
import java.util.Set;

import com.lifeos.entity.Party;
import com.lifeos.enums.PartyRole;
import com.lifeos.enums.PartyType;

public record PartyResponse(
		Long id,
		Long workspaceId,
		String name,
		PartyType type,
		Set<PartyRole> roles,
		String email,
		String phone,
		String notes,
		LocalDateTime createdAt) {

	public static PartyResponse from(Party party) {
		return new PartyResponse(
				party.getId(),
				party.getWorkspace().getId(),
				party.getName(),
				party.getType(),
				Set.copyOf(party.getRoles()),
				party.getEmail(),
				party.getPhone(),
				party.getNotes(),
				party.getCreatedAt());
	}

}
