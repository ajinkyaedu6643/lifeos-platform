package com.lifeos.service;

import java.util.List;
import java.util.Set;

import com.lifeos.dto.CreateTagRequest;
import com.lifeos.dto.TagResponse;
import com.lifeos.dto.UpdateTagRequest;
import com.lifeos.entity.Tag;

public interface TagService {

	TagResponse createTag(Long userId, CreateTagRequest request);

	List<TagResponse> getTags(Long userId, Long workspaceId);

	TagResponse updateTag(Long userId, Long tagId, UpdateTagRequest request);

	void deleteTag(Long userId, Long tagId);

	/** Returns the tags with these ids, and fails if any of them is not in the workspace. */
	Set<Tag> resolveTags(Long workspaceId, Set<Long> tagIds);

}
