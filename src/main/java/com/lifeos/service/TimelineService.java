package com.lifeos.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.lifeos.dto.TimelineEventResponse;
import com.lifeos.entity.TimelineEvent;
import com.lifeos.entity.WorkspaceMember;
import com.lifeos.enums.EntityType;
import com.lifeos.enums.TimelineEventType;
import com.lifeos.enums.WorkspaceRole;
import com.lifeos.repository.TimelineEventRepository;

@Service
public class TimelineService {

	private final TimelineEventRepository timelineEventRepository;
	private final WorkspaceAccessService workspaceAccessService;

	public TimelineService(TimelineEventRepository timelineEventRepository,
			WorkspaceAccessService workspaceAccessService) {
		this.timelineEventRepository = timelineEventRepository;
		this.workspaceAccessService = workspaceAccessService;
	}

	/** Joins the caller's transaction, so an event exists only if the change it describes does. */
	@Transactional(propagation = Propagation.MANDATORY)
	public void record(WorkspaceMember actor, TimelineEventType eventType, EntityType entityType, Long entityId,
			String title, String description) {
		TimelineEvent event = new TimelineEvent();
		event.setWorkspace(actor.getWorkspace());
		event.setActor(actor.getUser());
		event.setEventType(eventType);
		event.setEntityType(entityType);
		event.setEntityId(entityId);
		event.setTitle(title);
		event.setDescription(description);
		timelineEventRepository.save(event);
	}

	@Transactional(readOnly = true)
	public Page<TimelineEventResponse> getTimeline(Long userId, Long workspaceId, Pageable pageable) {
		workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.VIEWER);
		return timelineEventRepository
				.findByWorkspaceIdOrderByIdDesc(workspaceId,
						PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()))
				.map(TimelineEventResponse::from);
	}

}
