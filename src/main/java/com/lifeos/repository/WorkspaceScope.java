package com.lifeos.repository;

import org.springframework.data.jpa.domain.Specification;

import com.lifeos.entity.WorkspaceMember;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

/** Query conditions shared by everything that belongs to a workspace. */
public final class WorkspaceScope {

	private WorkspaceScope() {
	}

	/** Limits results to workspaces the user belongs to. Every search must include this. */
	public static <T> Specification<T> visibleTo(Long userId) {
		return (root, query, builder) -> {
			Subquery<Long> workspaceIds = query.subquery(Long.class);
			Root<WorkspaceMember> member = workspaceIds.from(WorkspaceMember.class);
			workspaceIds.select(member.get("workspace").get("id"))
					.where(builder.equal(member.get("user").get("id"), userId));
			return root.get("workspace").get("id").in(workspaceIds);
		};
	}

	public static <T> Specification<T> inWorkspace(Long workspaceId) {
		return (root, query, builder) -> workspaceId == null ? null
				: builder.equal(root.get("workspace").get("id"), workspaceId);
	}

	/** Case-insensitive search for text anywhere in one of the attributes. */
	public static <T> Specification<T> containsText(String text, String... attributes) {
		return (root, query, builder) -> {
			if (text == null || text.isBlank()) {
				return null;
			}
			String escaped = text.strip().toLowerCase()
					.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
			var matches = builder.disjunction();
			for (String attribute : attributes) {
				Expression<String> value = builder.lower(root.get(attribute));
				matches = builder.or(matches, builder.like(value, "%" + escaped + "%", '\\'));
			}
			return matches;
		};
	}

}
