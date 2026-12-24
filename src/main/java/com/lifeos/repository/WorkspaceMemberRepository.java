package com.lifeos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lifeos.entity.WorkspaceMember;

@Repository
public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, Long> {

	@EntityGraph(attributePaths = "workspace")
	Optional<WorkspaceMember> findByWorkspaceIdAndUserId(Long workspaceId, Long userId);

	@EntityGraph(attributePaths = "workspace")
	List<WorkspaceMember> findByUserIdOrderByWorkspaceId(Long userId);

	@EntityGraph(attributePaths = "user")
	List<WorkspaceMember> findByWorkspaceIdOrderById(Long workspaceId);

	boolean existsByWorkspaceIdAndUserId(Long workspaceId, Long userId);

}
