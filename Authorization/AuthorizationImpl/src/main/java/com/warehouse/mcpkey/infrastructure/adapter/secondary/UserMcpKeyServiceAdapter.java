package com.warehouse.mcpkey.infrastructure.adapter.secondary;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.commonassets.enumeration.AccountLevel;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.McpKeyId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.mcpkey.application.port.secondary.UserMcpKeyServicePort;
import com.warehouse.auth.application.port.primary.UserPort;

public class UserMcpKeyServiceAdapter implements UserMcpKeyServicePort {

    private final UserPort userPort;

    private final CurrentUserApiService currentUserApiService;

    public UserMcpKeyServiceAdapter(final UserPort userPort, final CurrentUserApiService currentUserApiService) {
        this.userPort = userPort;
        this.currentUserApiService = currentUserApiService;
    }

    @Override
    public void requireManageableUser(final UserId userId) {
        final OrganizationUser administrator = this.userPort.findUser(this.currentUserApiService.getCurrentUserId());
        final OrganizationUser target = this.userPort.findUser(userId);
        if (administrator == null || Boolean.TRUE.equals(administrator.isDeleted())
                || !administrator.getLevel().isAtLeast(AccountLevel.ADMIN) || target == null
                || Boolean.TRUE.equals(target.isDeleted())
                || (!administrator.getUserId().equals(userId) && !administrator.canManage(target))) {
            throw new ProblemDetailsException(ProblemCode.MCP_ACCESS_MANAGEMENT_FORBIDDEN, 403,
                    "User MCP access cannot be managed by current user");
        }
    }

    @Override
    public void assignMcpKey(final UserId userId, final McpKeyId mcpKeyId) {
        this.userPort.assignMcpKey(userId, mcpKeyId);
    }

    @Override
    public void removeMcpKey(final UserId userId, final McpKeyId mcpKeyId) {
        this.userPort.removeMcpKey(userId, mcpKeyId);
    }
}
