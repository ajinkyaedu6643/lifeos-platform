package com.lifeos.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lifeos.entity.TimelineEvent;

@Repository
public interface TimelineEventRepository extends JpaRepository<TimelineEvent, Long> {

	@EntityGraph(attributePaths = "actor")
	Page<TimelineEvent> findByWorkspaceIdOrderByIdDesc(Long workspaceId, Pageable pageable);

}
