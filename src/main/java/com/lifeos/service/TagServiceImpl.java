package com.lifeos.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lifeos.dto.CreateTagRequest;
import com.lifeos.dto.TagResponse;
import com.lifeos.dto.UpdateTagRequest;
import com.lifeos.entity.Tag;
import com.lifeos.entity.WorkspaceMember;
import com.lifeos.enums.WorkspaceRole;
import com.lifeos.exception.ConflictException;
import com.lifeos.exception.InvalidRequestException;
import com.lifeos.exception.ResourceNotFoundException;
import com.lifeos.repository.TagRepository;

@Service
public class TagServiceImpl implements TagService {

	private final TagRepository tagRepository;
	private final WorkspaceAccessService workspaceAccessService;

	public TagServiceImpl(TagRepository tagRepository, WorkspaceAccessService workspaceAccessService) {
		this.tagRepository = tagRepository;
		this.workspaceAccessService = workspaceAccessService;
	}

	@Override
	@Transactional
	public TagResponse createTag(Long userId, CreateTagRequest request) {
		WorkspaceMember actor = workspaceAccessService.requireRole(userId, request.workspaceId(),
				WorkspaceRole.MEMBER);
		if (tagRepository.existsByWorkspaceIdAndNameIgnoreCase(request.workspaceId(), request.name())) {
			throw nameTaken();
		}

		Tag tag = new Tag();
		tag.setWorkspace(actor.getWorkspace());
		tag.setName(request.name());
		tag.setDescription(request.description());
		tag.setColor(request.color());
		return TagResponse.from(tagRepository.save(tag));
	}

	@Override
	@Transactional(readOnly = true)
	public List<TagResponse> getTags(Long userId, Long workspaceId) {
		workspaceAccessService.requireRole(userId, workspaceId, WorkspaceRole.VIEWER);
		return tagRepository.findByWorkspaceIdOrderByName(workspaceId).stream().map(TagResponse::from).toList();
	}

	@Override
	@Transactional
	public TagResponse updateTag(Long userId, Long tagId, UpdateTagRequest request) {
		Tag tag = findForChange(userId, tagId);
		if (tagRepository.existsByWorkspaceIdAndNameIgnoreCaseAndIdNot(tag.getWorkspace().getId(), request.name(),
				tagId)) {
			throw nameTaken();
		}
		tag.setName(request.name());
		tag.setDescription(request.description());
		tag.setColor(request.color());
		return TagResponse.from(tag);
	}

	@Override
	@Transactional
	public void deleteTag(Long userId, Long tagId) {
		tagRepository.delete(findForChange(userId, tagId));
	}

	@Override
	@Transactional(readOnly = true)
	public Set<Tag> resolveTags(Long workspaceId, Set<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return new HashSet<>();
		}
		Set<Tag> tags = new HashSet<>(tagRepository.findByWorkspaceIdAndIdIn(workspaceId, tagIds));
		if (tags.size() != tagIds.size()) {
			throw new InvalidRequestException("Some tags do not exist in this workspace");
		}
		return tags;
	}

	private Tag findForChange(Long userId, Long tagId) {
		Tag tag = tagRepository.findById(tagId).orElseThrow(() -> new ResourceNotFoundException("Tag"));
		workspaceAccessService.requireRole(userId, tag.getWorkspace().getId(), WorkspaceRole.MEMBER, "Tag");
		return tag;
	}

	private ConflictException nameTaken() {
		return new ConflictException("The workspace already has a tag with this name");
	}

}
