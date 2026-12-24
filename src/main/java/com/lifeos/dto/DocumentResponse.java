package com.lifeos.dto;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import com.lifeos.entity.Document;

public record DocumentResponse(
		Long id,
		Long workspaceId,
		String title,
		String description,
		String originalFilename,
		String contentType,
		Long fileSize,
		String checksum,
		Long uploadedByPartyId,
		List<TagResponse> tags,
		LocalDateTime uploadedAt) {

	public static DocumentResponse from(Document document) {
		return new DocumentResponse(
				document.getId(),
				document.getWorkspace().getId(),
				document.getTitle(),
				document.getDescription(),
				document.getOriginalFilename(),
				document.getContentType(),
				document.getFileSize(),
				document.getChecksum(),
				document.getUploadedBy() == null ? null : document.getUploadedBy().getId(),
				document.getTags().stream()
						.map(TagResponse::from)
						.sorted(Comparator.comparing(TagResponse::name))
						.toList(),
				document.getUploadAt());
	}

}
