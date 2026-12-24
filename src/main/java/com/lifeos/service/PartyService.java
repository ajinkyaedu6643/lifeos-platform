package com.lifeos.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.lifeos.dto.CreatePartyRequest;
import com.lifeos.dto.PartyResponse;
import com.lifeos.dto.UpdatePartyRequest;
import com.lifeos.enums.PartyRole;
import com.lifeos.enums.PartyType;

public interface PartyService {

	PartyResponse createParty(Long userId, CreatePartyRequest request);

	/** Every filter is optional. Without a workspace, searches all of the user's workspaces. */
	Page<PartyResponse> searchParties(Long userId, Long workspaceId, PartyType type, PartyRole role, String query,
			Pageable pageable);

	PartyResponse getParty(Long userId, Long partyId);

	PartyResponse updateParty(Long userId, Long partyId, UpdatePartyRequest request);

	void deleteParty(Long userId, Long partyId);

}
