package com.lifeos.enums;

public enum WorkspaceRole {
	OWNER,
	ADMIN,
	MEMBER,
	VIEWER;

	/** Roles are declared from most to least powerful. */
	public boolean isAtLeast(WorkspaceRole minimum) {
		return ordinal() <= minimum.ordinal();
	}

}
