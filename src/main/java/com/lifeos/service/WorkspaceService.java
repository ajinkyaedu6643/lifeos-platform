package com.lifeos.service;

import java.util.List;

import com.lifeos.dto.AddMemberRequest;
import com.lifeos.dto.CreateWorkspaceRequest;
import com.lifeos.dto.MemberResponse;
import com.lifeos.dto.UpdateWorkspaceRequest;
import com.lifeos.dto.WorkspaceResponse;
import com.lifeos.enums.WorkspaceRole;

public interface WorkspaceService {

	WorkspaceResponse createWorkspace(Long userId, CreateWorkspaceRequest request);

	List<WorkspaceResponse> getWorkspaces(Long userId);

	WorkspaceResponse getWorkspace(Long userId, Long workspaceId);

	WorkspaceResponse updateWorkspace(Long userId, Long workspaceId, UpdateWorkspaceRequest request);

	List<MemberResponse> getMembers(Long userId, Long workspaceId);

	MemberResponse addMember(Long userId, Long workspaceId, AddMemberRequest request);

	MemberResponse changeMemberRole(Long userId, Long workspaceId, Long memberUserId, WorkspaceRole role);

	void removeMember(Long userId, Long workspaceId, Long memberUserId);

}
