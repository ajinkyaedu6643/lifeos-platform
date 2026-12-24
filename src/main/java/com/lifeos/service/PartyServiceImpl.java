package com.lifeos.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lifeos.dto.CreatePartyRequest;
import com.lifeos.dto.PartyResponse;
import com.lifeos.dto.UpdatePartyRequest;
import com.lifeos.entity.Party;
import com.lifeos.entity.WorkspaceMember;
import com.lifeos.enums.EntityType;
import com.lifeos.enums.PartyRole;
import com.lifeos.enums.PartyType;
import com.lifeos.enums.TimelineEventType;
import com.lifeos.enums.WorkspaceRole;
import com.lifeos.exception.ResourceNotFoundException;
import com.lifeos.repository.DocumentRepository;
import com.lifeos.repository.PartyRepository;
import com.lifeos.repository.WorkspaceScope;

@Service
public class PartyServiceImpl implements PartyService {

	private final PartyRepository partyRepository;
	private final DocumentRepository documentRepository;
	private final WorkspaceAccessService workspaceAccessService;
	private final TimelineService timelineService;

	public PartyServiceImpl(
			PartyRepository partyRepository,
			DocumentRepository documentRepository,
			WorkspaceAccessService workspaceAccessService,
			TimelineService timelineService) {
		this.partyRepository = partyRepository;
		this.documentRepository = documentRepository;
		this.workspaceAccessService = workspaceAccessService;
		this.timelineService = timelineService;
	}

	@Override
	@Transactional
	public PartyResponse createParty(Long userId, CreatePartyRequest request) {
		WorkspaceMember actor = workspaceAccessService.requireRole(userId, request.workspaceId(),
				WorkspaceRole.MEMBER);

		Party party = new Party();
		party.setWorkspace(actor.getWorkspace());
		apply(party, request.name(), request.type(), request.roles(), request.email(), request.phone(),
				request.notes());
		partyRepository.save(party);

		timelineService.record(actor, TimelineEventType.PARTY_CREATED, EntityType.PARTY, party.getId(),
				"Party created", "Created party: " + party.getName());
		return PartyResponse.from(party);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<PartyResponse> searchParties(Long userId, Long workspaceId, PartyType type, PartyRole role,
			String query, Pageable pageable) {
		if (workspaceId != null) {
			workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.VIEWER);
		}
		Specification<Party> filter = WorkspaceScope.<Party>visibleTo(userId)
				.and(WorkspaceScope.inWorkspace(workspaceId))
				.and(WorkspaceScope.containsText(query, "name", "email", "phone", "notes"))
				.and((root, criteria, builder) -> type == null ? null : builder.equal(root.get("type"), type))
				.and((root, criteria, builder) -> role == null ? null : builder.isMember(role, root.get("roles")));
		return partyRepository
				.findAll(filter, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
						Sort.by("name", "id")))
				.map(PartyResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public PartyResponse getParty(Long userId, Long partyId) {
		Party party = find(partyId);
		requireRole(userId, party, WorkspaceRole.VIEWER);
		return PartyResponse.from(party);
	}

	@Override
	@Transactional
	public PartyResponse updateParty(Long userId, Long partyId, UpdatePartyRequest request) {
		Party party = find(partyId);
		WorkspaceMember actor = requireRole(userId, party, WorkspaceRole.MEMBER);
		apply(party, request.name(), request.type(), request.roles(), request.email(), request.phone(),
				request.notes());

		timelineService.record(actor, TimelineEventType.PARTY_UPDATED, EntityType.PARTY, partyId,
				"Party updated", "Updated party: " + party.getName());
		return PartyResponse.from(party);
	}

	/** Documents the party uploaded are kept, without the link to it. */
	@Override
	@Transactional
	public void deleteParty(Long userId, Long partyId) {
		Party party = find(partyId);
		WorkspaceMember actor = requireRole(userId, party, WorkspaceRole.MEMBER);

		timelineService.record(actor, TimelineEventType.PARTY_DELETED, EntityType.PARTY, partyId,
				"Party deleted", "Deleted party: " + party.getName());
		documentRepository.clearUploadedBy(party);
		partyRepository.delete(party);
	}

	private Party find(Long partyId) {
		return partyRepository.findById(partyId).orElseThrow(() -> new ResourceNotFoundException("Party"));
	}

	private WorkspaceMember requireRole(Long userId, Party party, WorkspaceRole minimum) {
		return workspaceAccessService.requireRole(userId, party.getWorkspace().getId(), minimum, "Party");
	}

	private void apply(Party party, String name, PartyType type, Set<PartyRole> roles, String email, String phone,
			String notes) {
		party.setName(name);
		party.setType(type);
		party.setRoles(roles == null ? new HashSet<>() : new HashSet<>(roles));
		party.setEmail(email);
		party.setPhone(phone);
		party.setNotes(notes);
	}

}
