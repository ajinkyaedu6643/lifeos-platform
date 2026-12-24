package com.lifeos.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.lifeos.entity.WorkspaceMember;
import com.lifeos.enums.WorkspaceRole;
import com.lifeos.exception.ResourceNotFoundException;
import com.lifeos.repository.WorkspaceMemberRepository;

/** The single place that decides what a user may do inside a workspace. */
@Service
public class WorkspaceAccessService {

	private final WorkspaceMemberRepository workspaceMemberRepository;

	public WorkspaceAccessService(WorkspaceMemberRepository workspaceMemberRepository) {
		this.workspaceMemberRepository = workspaceMemberRepository;
	}

	public WorkspaceMember requireRole(Long userId, Long workspaceId, WorkspaceRole minimum) {
		return requireRole(userId, workspaceId, minimum, "Workspace");
	}

	/**
	 * Returns the user's membership if it has at least the given role. To someone who is not
	 * a member, the resource appears not to exist, so that ids reveal nothing.
	 */
	public WorkspaceMember requireRole(Long userId, Long workspaceId, WorkspaceRole minimum, String resource) {
		WorkspaceMember membership = workspaceMemberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
				.orElseThrow(() -> new ResourceNotFoundException(resource));
		if (!membership.getRole().isAtLeast(minimum)) {
			throw new AccessDeniedException("This needs the " + minimum + " role in the workspace");
		}
		return membership;
	}

}
