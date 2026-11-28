package com.warehouse.auth.domain.vo;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.commonassets.identificator.DepartmentCode;

public record UserResponse(String username, DepartmentCode departmentCode, boolean nonExpired, boolean enabled,
		boolean nonLocked) {

	public static UserResponse from(final OrganizationUser user, final DepartmentCode departmentCode) {
		return new UserResponse(user.getUsername(), departmentCode, false, user.isDeleted(),
				user.isInitial());
	}

	public static UserResponseBuilder builder() {
		return new UserResponseBuilder();
	}

	public static class UserResponseBuilder {

		private String username;
		private DepartmentCode departmentCode;
		private boolean nonExpired;
		private boolean enabled;
		private boolean nonLocked;

		UserResponseBuilder() {
		}

		public UserResponseBuilder username(final String username) {
			this.username = username;
			return this;
		}

		public UserResponseBuilder departmentCode(final DepartmentCode departmentCode) {
			this.departmentCode = departmentCode;
			return this;
		}

		public UserResponseBuilder nonExpired(final boolean nonExpired) {
			this.nonExpired = nonExpired;
			return this;
		}

		public UserResponseBuilder enabled(final boolean enabled) {
			this.enabled = enabled;
			return this;
		}

		public UserResponseBuilder nonLocked(final boolean nonLocked) {
			this.nonLocked = nonLocked;
			return this;
		}

		public UserResponse build() {
			return new UserResponse(username, departmentCode, nonExpired, enabled, nonLocked);
		}
	}
}
