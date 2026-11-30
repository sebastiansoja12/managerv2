package com.warehouse.e2e.base;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;

public final class E2EOperators {

    public static final String TWO_OPERATORS_SEED = "sql/base/two-operators-seed.sql";

    public static final OperatorId OPERATOR_A = new OperatorId(2001L);

    public static final OperatorId OPERATOR_B = new OperatorId(2002L);

    public static final ShipmentId OPERATOR_A_SHIPMENT = new ShipmentId(2301L);

    public static final ShipmentId OPERATOR_B_SHIPMENT = new ShipmentId(2302L);

    public static final String PLATFORM_OWNER_USERNAME = "e2e.owner@manager.local";

    private E2EOperators() {
    }
}
