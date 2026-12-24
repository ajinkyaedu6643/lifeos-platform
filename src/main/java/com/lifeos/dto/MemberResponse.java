package com.lifeos.dto;

import com.lifeos.entity.WorkspaceMember;
import com.lifeos.enums.WorkspaceRole;

public record MemberResponse(
		Long userId,
		String username,
		WorkspaceRole role) {

	public static MemberResponse from(WorkspaceMember member) {
		return new MemberResponse(
				member.getUser().getId(),
				member.getUser().getUsername(),
				member.getRole());
	}

}
