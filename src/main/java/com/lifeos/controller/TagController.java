package com.lifeos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.lifeos.dto.CreateTagRequest;
import com.lifeos.dto.TagResponse;
import com.lifeos.dto.UpdateTagRequest;
import com.lifeos.security.AuthenticatedUser;
import com.lifeos.service.TagService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tags")
public class TagController {

	private final TagService tagService;

	public TagController(TagService tagService) {
		this.tagService = tagService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TagResponse createTag(@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody CreateTagRequest request) {
		return tagService.createTag(user.getId(), request);
	}

	@GetMapping
	public List<TagResponse> getTags(@AuthenticationPrincipal AuthenticatedUser user,
			@RequestParam Long workspaceId) {
		return tagService.getTags(user.getId(), workspaceId);
	}

	@PutMapping("/{tagId}")
	public TagResponse updateTag(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long tagId,
			@Valid @RequestBody UpdateTagRequest request) {
		return tagService.updateTag(user.getId(), tagId, request);
	}

	@DeleteMapping("/{tagId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteTag(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long tagId) {
		tagService.deleteTag(user.getId(), tagId);
	}

}
