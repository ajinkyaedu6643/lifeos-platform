package com.lifeos.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lifeos.entity.Tag;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

	List<Tag> findByWorkspaceIdOrderByName(Long workspaceId);

	List<Tag> findByWorkspaceIdAndIdIn(Long workspaceId, Set<Long> ids);

	boolean existsByWorkspaceIdAndNameIgnoreCase(Long workspaceId, String name);

	boolean existsByWorkspaceIdAndNameIgnoreCaseAndIdNot(Long workspaceId, String name, Long id);

}
