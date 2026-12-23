package com.warehouse.terminal.domain.vo;

import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;

public record User(UserId userId, DepartmentCode departmentCode, Username username, TenantId operatorId) {
    public static User from(final UserDto user) {
        if (user == null) {
            return null;
        }
        final TenantId operatorId = user.operatorId() != null ? new TenantId(user.operatorId().value()) : null;
        return new User(new UserId(user.userId().value()), new DepartmentCode(user.departmentCode()),
                new Username(user.username()), operatorId);
    }
}
