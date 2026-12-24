package com.lifeos.dto;

import java.time.LocalDateTime;

import com.lifeos.entity.TimelineEvent;
import com.lifeos.enums.EntityType;
import com.lifeos.enums.TimelineEventType;

public record TimelineEventResponse(
		Long id,
		TimelineEventType eventType,
		String title,
		String description,
		EntityType entityType,
		Long entityId,
		String actor,
		LocalDateTime createdAt) {

	public static TimelineEventResponse from(TimelineEvent event) {
		return new TimelineEventResponse(
				event.getId(),
				event.getEventType(),
				event.getTitle(),
				event.getDescription(),
				event.getEntityType(),
				event.getEntityId(),
				event.getActor() == null ? null : event.getActor().getUsername(),
				event.getCreatedAt());
	}

}
