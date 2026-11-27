package com.warehouse.e2e.base;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

public enum E2EUser {

    OPERATOR_A_ADMIN(new UserId(2101L), "e2e.a.admin@manager.local", E2EOperators.OPERATOR_A),
    OPERATOR_A_MANAGER(new UserId(2102L), "e2e.a.manager@manager.local", E2EOperators.OPERATOR_A),
    OPERATOR_A_SUPPLIER(new UserId(2103L), "e2e.a.supplier@manager.local", E2EOperators.OPERATOR_A),
    OPERATOR_A_USER(new UserId(2104L), "e2e.a.user@manager.local", E2EOperators.OPERATOR_A),
    OPERATOR_B_ADMIN(new UserId(2201L), "e2e.b.admin@manager.local", E2EOperators.OPERATOR_B),
    OPERATOR_B_MANAGER(new UserId(2202L), "e2e.b.manager@manager.local", E2EOperators.OPERATOR_B),
    OPERATOR_B_SUPPLIER(new UserId(2203L), "e2e.b.supplier@manager.local", E2EOperators.OPERATOR_B),
    OPERATOR_B_USER(new UserId(2204L), "e2e.b.user@manager.local", E2EOperators.OPERATOR_B);

    public static final String PASSWORD = "E2e-Mcp-Password-1";

    private final UserId userId;

    private final String username;

    private final OperatorId operatorId;

    E2EUser(final UserId userId, final String username, final OperatorId operatorId) {
        this.userId = userId;
        this.username = username;
        this.operatorId = operatorId;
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
}
