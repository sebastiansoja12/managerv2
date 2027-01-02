package com.warehouse.terminal.infrastructure.adapter.secondary;

import com.warehouse.auth.UserApiService;
import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.application.port.secondary.UserServicePort;
import com.warehouse.terminal.domain.vo.User;

public class UserServiceAdapter implements UserServicePort {

    private final UserApiService userApiService;

    public UserServiceAdapter(final UserApiService userApiService) {
        this.userApiService = userApiService;
    }

    @Override
    public User findUserById(final UserId userId) {
        final UserDto user = this.userApiService.findById(userId);
        return toUser(user);
    }

    @Override
    public User findUserByUsername(final String username) {
        final UserDto user = this.userApiService.findByUsername(username);
        return toUser(user);
    }

    private User toUser(final UserDto user) {
        if (user == null) {
            return null;
        }
        final TenantId tenantId = user.tenantId() != null ? new TenantId(user.tenantId().value()) : null;
        return new User(new UserId(user.userId().value()), new DepartmentCode(user.departmentCode()),
                new Username(user.username()), tenantId);
    }
}
