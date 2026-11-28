package com.warehouse.e2e.base;

import java.util.EnumSet;
import java.util.Set;

import com.warehouse.commonassets.enumeration.AccountLevel;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

public enum E2EUser {

    OPERATOR_A_ADMIN(new UserId(2101L), "e2e.a.admin@manager.local", E2EOperators.OPERATOR_A, AccountLevel.ADMIN,
            Permissions.ADMIN),
    OPERATOR_A_MANAGER(new UserId(2102L), "e2e.a.manager@manager.local", E2EOperators.OPERATOR_A,
            AccountLevel.MANAGER, Permissions.MANAGER),
    OPERATOR_A_SUPPLIER(new UserId(2103L), "e2e.a.supplier@manager.local", E2EOperators.OPERATOR_A, AccountLevel.USER,
            Permissions.SUPPLIER),
    OPERATOR_A_USER(new UserId(2104L), "e2e.a.user@manager.local", E2EOperators.OPERATOR_A, AccountLevel.USER,
            Set.of()),
    OPERATOR_B_ADMIN(new UserId(2201L), "e2e.b.admin@manager.local", E2EOperators.OPERATOR_B, AccountLevel.ADMIN,
            Permissions.ADMIN),
    OPERATOR_B_MANAGER(new UserId(2202L), "e2e.b.manager@manager.local", E2EOperators.OPERATOR_B,
            AccountLevel.MANAGER, Permissions.MANAGER),
    OPERATOR_B_SUPPLIER(new UserId(2203L), "e2e.b.supplier@manager.local", E2EOperators.OPERATOR_B, AccountLevel.USER,
            Permissions.SUPPLIER),
    OPERATOR_B_USER(new UserId(2204L), "e2e.b.user@manager.local", E2EOperators.OPERATOR_B, AccountLevel.USER,
            Set.of()),
    OPERATOR_B_SUPERADMIN(new UserId(2205L), "e2e.b.superadmin@manager.local", E2EOperators.OPERATOR_B,
            AccountLevel.SUPERADMIN, Permissions.ADMIN);

    public static final String PASSWORD = "E2e-Mcp-Password-1";

    private final UserId userId;

    private final String username;

    private final OperatorId operatorId;

    private final AccountLevel level;

    private final Set<UserPermission> permissions;

    E2EUser(final UserId userId, final String username, final OperatorId operatorId, final AccountLevel level,
            final Set<UserPermission> permissions) {
        this.userId = userId;
        this.username = username;
        this.operatorId = operatorId;
        this.level = level;
        this.permissions = permissions;
    }

    public UserId userId() {
        return userId;
    }

    public String username() {
        return username;
    }

    public OperatorId operatorId() {
        return operatorId;
    }

    public AccountLevel level() {
        return level;
    }

    public Set<UserPermission> permissions() {
        return permissions;
    }

    private static final class Permissions {

        private static final Set<UserPermission> MANAGER = EnumSet.of(UserPermission.ROLE_MANAGER_READ,
                UserPermission.ROLE_MANAGER_UPDATE, UserPermission.ROLE_MANAGER_CREATE,
                UserPermission.ROLE_MANAGER_DELETE);

        private static final Set<UserPermission> ADMIN = EnumSet.of(UserPermission.ROLE_ADMIN_READ,
                UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_ADMIN_CREATE, UserPermission.ROLE_ADMIN_DELETE,
                UserPermission.ROLE_MANAGER_READ, UserPermission.ROLE_MANAGER_UPDATE,
                UserPermission.ROLE_MANAGER_CREATE, UserPermission.ROLE_MANAGER_DELETE);

        private static final Set<UserPermission> SUPPLIER = EnumSet.of(UserPermission.ROLE_SUPPLIER_READ,
                UserPermission.ROLE_SUPPLIER_UPDATE, UserPermission.ROLE_SUPPLIER_CREATE,
                UserPermission.ROLE_SUPPLIER_DELETE);
    }
}
