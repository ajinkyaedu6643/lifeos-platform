package com.lifeos.dto;

import com.lifeos.entity.Tag;

public record TagResponse(
		Long id,
		Long workspaceId,
		String name,
		String description,
		String color) {

	public static TagResponse from(Tag tag) {
		return new TagResponse(
				tag.getId(),
				tag.getWorkspace().getId(),
				tag.getName(),
				tag.getDescription(),
				tag.getColor());
	}

}
