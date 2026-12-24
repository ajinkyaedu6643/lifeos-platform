package com.lifeos.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.lifeos.dto.AddMemberRequest;
import com.lifeos.dto.ChangeMemberRoleRequest;
import com.lifeos.dto.CreateWorkspaceRequest;
import com.lifeos.dto.MemberResponse;
import com.lifeos.dto.TimelineEventResponse;
import com.lifeos.dto.UpdateWorkspaceRequest;
import com.lifeos.dto.WorkspaceResponse;
import com.lifeos.security.AuthenticatedUser;
import com.lifeos.service.TimelineService;
import com.lifeos.service.WorkspaceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {

	private final WorkspaceService workspaceService;
	private final TimelineService timelineService;

	public WorkspaceController(WorkspaceService workspaceService, TimelineService timelineService) {
		this.workspaceService = workspaceService;
		this.timelineService = timelineService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public WorkspaceResponse createWorkspace(@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody CreateWorkspaceRequest request) {
		return workspaceService.createWorkspace(user.getId(), request);
	}

	@GetMapping
	public List<WorkspaceResponse> getWorkspaces(@AuthenticationPrincipal AuthenticatedUser user) {
		return workspaceService.getWorkspaces(user.getId());
	}

	@GetMapping("/{workspaceId}")
	public WorkspaceResponse getWorkspace(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long workspaceId) {
		return workspaceService.getWorkspace(user.getId(), workspaceId);
	}

	@PutMapping("/{workspaceId}")
	public WorkspaceResponse updateWorkspace(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long workspaceId, @Valid @RequestBody UpdateWorkspaceRequest request) {
		return workspaceService.updateWorkspace(user.getId(), workspaceId, request);
	}

	@GetMapping("/{workspaceId}/members")
	public List<MemberResponse> getMembers(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long workspaceId) {
		return workspaceService.getMembers(user.getId(), workspaceId);
	}

	@PostMapping("/{workspaceId}/members")
	@ResponseStatus(HttpStatus.CREATED)
	public MemberResponse addMember(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long workspaceId, @Valid @RequestBody AddMemberRequest request) {
		return workspaceService.addMember(user.getId(), workspaceId, request);
	}

	@PutMapping("/{workspaceId}/members/{memberUserId}")
	public MemberResponse changeMemberRole(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long workspaceId, @PathVariable Long memberUserId,
			@Valid @RequestBody ChangeMemberRoleRequest request) {
		return workspaceService.changeMemberRole(user.getId(), workspaceId, memberUserId, request.role());
	}

	@DeleteMapping("/{workspaceId}/members/{memberUserId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeMember(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long workspaceId,
			@PathVariable Long memberUserId) {
		workspaceService.removeMember(user.getId(), workspaceId, memberUserId);
	}

	@GetMapping("/{workspaceId}/timeline")
	public Page<TimelineEventResponse> getTimeline(@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable Long workspaceId, @ParameterObject Pageable pageable) {
		return timelineService.getTimeline(user.getId(), workspaceId, pageable);
	}

}
