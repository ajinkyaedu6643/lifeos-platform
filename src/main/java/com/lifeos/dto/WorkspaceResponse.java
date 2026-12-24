package com.lifeos.dto;

import java.time.LocalDateTime;

import com.lifeos.entity.Workspace;
import com.lifeos.entity.WorkspaceMember;
import com.lifeos.enums.WorkspaceRole;
import com.lifeos.enums.WorkspaceType;

/** A workspace as seen by one of its members. */
public record WorkspaceResponse(
		Long id,
		String name,
		String description,
		WorkspaceType type,
		Long ownerId,
		WorkspaceRole myRole,
		LocalDateTime createdAt) {

	public static WorkspaceResponse from(WorkspaceMember membership) {
		Workspace workspace = membership.getWorkspace();
		return new WorkspaceResponse(
				workspace.getId(),
				workspace.getName(),
				workspace.getDescription(),
				workspace.getType(),
				workspace.getOwner() == null ? null : workspace.getOwner().getId(),
				membership.getRole(),
				workspace.getCreatedAt());
	}

}
