package com.lifeos.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lifeos.dto.AddMemberRequest;
import com.lifeos.dto.CreateWorkspaceRequest;
import com.lifeos.dto.MemberResponse;
import com.lifeos.dto.UpdateWorkspaceRequest;
import com.lifeos.dto.WorkspaceResponse;
import com.lifeos.entity.User;
import com.lifeos.entity.Workspace;
import com.lifeos.entity.WorkspaceMember;
import com.lifeos.enums.EntityType;
import com.lifeos.enums.TimelineEventType;
import com.lifeos.enums.WorkspaceRole;
import com.lifeos.exception.ConflictException;
import com.lifeos.exception.InvalidRequestException;
import com.lifeos.exception.ResourceNotFoundException;
import com.lifeos.repository.UserRepository;
import com.lifeos.repository.WorkspaceMemberRepository;
import com.lifeos.repository.WorkspaceRepository;

@Service
public class WorkspaceServiceImpl implements WorkspaceService {

	private final WorkspaceRepository workspaceRepository;
	private final WorkspaceMemberRepository workspaceMemberRepository;
	private final UserRepository userRepository;
	private final WorkspaceAccessService workspaceAccessService;
	private final TimelineService timelineService;

	public WorkspaceServiceImpl(
			WorkspaceRepository workspaceRepository,
			WorkspaceMemberRepository workspaceMemberRepository,
			UserRepository userRepository,
			WorkspaceAccessService workspaceAccessService,
			TimelineService timelineService) {
		this.workspaceRepository = workspaceRepository;
		this.workspaceMemberRepository = workspaceMemberRepository;
		this.userRepository = userRepository;
		this.workspaceAccessService = workspaceAccessService;
		this.timelineService = timelineService;
	}

	@Override
	@Transactional
	public WorkspaceResponse createWorkspace(Long userId, CreateWorkspaceRequest request) {
		User owner = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"));

		Workspace workspace = new Workspace();
		workspace.setName(request.name());
		workspace.setDescription(request.description());
		workspace.setType(request.type());
		workspace.setOwner(owner);
		workspace.setCreatedBy(owner);
		workspaceRepository.save(workspace);

		WorkspaceMember membership = saveMember(workspace, owner, WorkspaceRole.OWNER);
		timelineService.record(membership, TimelineEventType.WORKSPACE_CREATED, EntityType.WORKSPACE,
				workspace.getId(), "Workspace created", "Created workspace: " + workspace.getName());
		return WorkspaceResponse.from(membership);
	}

	@Override
	@Transactional(readOnly = true)
	public List<WorkspaceResponse> getWorkspaces(Long userId) {
		return workspaceMemberRepository.findByUserIdOrderByWorkspaceId(userId).stream()
				.map(WorkspaceResponse::from)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public WorkspaceResponse getWorkspace(Long userId, Long workspaceId) {
		return WorkspaceResponse.from(
				workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.VIEWER));
	}

	@Override
	@Transactional
	public WorkspaceResponse updateWorkspace(Long userId, Long workspaceId, UpdateWorkspaceRequest request) {
		WorkspaceMember actor = workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.ADMIN);
		Workspace workspace = actor.getWorkspace();
		workspace.setName(request.name());
		workspace.setDescription(request.description());
		workspace.setType(request.type());

		timelineService.record(actor, TimelineEventType.WORKSPACE_UPDATED, EntityType.WORKSPACE,
				workspaceId, "Workspace updated", "Updated workspace: " + workspace.getName());
		return WorkspaceResponse.from(actor);
	}

	@Override
	@Transactional(readOnly = true)
	public List<MemberResponse> getMembers(Long userId, Long workspaceId) {
		workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.VIEWER);
		return workspaceMemberRepository.findByWorkspaceIdOrderById(workspaceId).stream()
				.map(MemberResponse::from)
				.toList();
	}

	@Override
	@Transactional
	public MemberResponse addMember(Long userId, Long workspaceId, AddMemberRequest request) {
		WorkspaceMember actor = workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.ADMIN);
		requireMayGrant(actor, request.role());

		User user = userRepository.findByUsername(request.username())
				.orElseThrow(() -> new ResourceNotFoundException("User"));
		if (workspaceMemberRepository.existsByWorkspaceIdAndUserId(workspaceId, user.getId())) {
			throw new ConflictException("User is already a member of this workspace");
		}

		WorkspaceMember member = saveMember(actor.getWorkspace(), user, request.role());
		timelineService.record(actor, TimelineEventType.MEMBER_ADDED, EntityType.USER, user.getId(),
				"Member added", "Added " + user.getUsername() + " as " + member.getRole());
		return MemberResponse.from(member);
	}

	@Override
	@Transactional
	public MemberResponse changeMemberRole(Long userId, Long workspaceId, Long memberUserId, WorkspaceRole role) {
		WorkspaceMember actor = workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.ADMIN);
		WorkspaceMember member = findMember(workspaceId, memberUserId);
		requireMayManage(actor, member);
		requireMayGrant(actor, role);

		member.setRole(role);
		timelineService.record(actor, TimelineEventType.MEMBER_ROLE_CHANGED, EntityType.USER, memberUserId,
				"Member role changed", "Changed " + member.getUser().getUsername() + " to " + role);
		return MemberResponse.from(member);
	}

	/** Members may remove themselves. Anyone else needs to be allowed to manage them. */
	@Override
	@Transactional
	public void removeMember(Long userId, Long workspaceId, Long memberUserId) {
		boolean leaving = userId.equals(memberUserId);
		WorkspaceMember actor = workspaceAccessService.requireRole(userId, workspaceId,
				leaving ? WorkspaceRole.VIEWER : WorkspaceRole.ADMIN);
		WorkspaceMember member = findMember(workspaceId, memberUserId);
		if (member.getRole() == WorkspaceRole.OWNER) {
			throw new InvalidRequestException("The owner cannot be removed from the workspace");
		}
		if (!leaving) {
			requireMayManage(actor, member);
		}

		String username = member.getUser().getUsername();
		timelineService.record(actor, TimelineEventType.MEMBER_REMOVED, EntityType.USER, memberUserId,
				"Member removed", leaving ? username + " left" : "Removed " + username);
		workspaceMemberRepository.delete(member);
	}

	private WorkspaceMember saveMember(Workspace workspace, User user, WorkspaceRole role) {
		WorkspaceMember member = new WorkspaceMember();
		member.setWorkspace(workspace);
		member.setUser(user);
		member.setRole(role);
		return workspaceMemberRepository.save(member);
	}

	private WorkspaceMember findMember(Long workspaceId, Long userId) {
		return workspaceMemberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Member"));
	}

	private void requireMayGrant(WorkspaceMember actor, WorkspaceRole role) {
		if (role == WorkspaceRole.OWNER) {
			throw new InvalidRequestException("A workspace has exactly one owner");
		}
		if (role == WorkspaceRole.ADMIN && actor.getRole() != WorkspaceRole.OWNER) {
			throw new AccessDeniedException("Only the owner can make someone an ADMIN");
		}
	}

	private void requireMayManage(WorkspaceMember actor, WorkspaceMember member) {
		if (member.getRole() == WorkspaceRole.OWNER) {
			throw new InvalidRequestException("The owner's role cannot be changed");
		}
		if (member.getRole() == WorkspaceRole.ADMIN && actor.getRole() != WorkspaceRole.OWNER) {
			throw new AccessDeniedException("Only the owner can manage an ADMIN");
		}
	}

}
