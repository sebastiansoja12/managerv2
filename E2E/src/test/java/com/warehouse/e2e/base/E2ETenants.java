package com.warehouse.e2e.base;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.ShipmentId;

public final class E2ETenants {

    public static final String TWO_TENANTS_SEED = "sql/base/two-tenants-seed.sql";

    public static final TenantId TENANT_A = new TenantId(2001L);

    public static final TenantId TENANT_B = new TenantId(2002L);

    public static final ShipmentId TENANT_A_SHIPMENT = new ShipmentId(2301L);

    public static final ShipmentId TENANT_B_SHIPMENT = new ShipmentId(2302L);

    public static final String PLATFORM_OWNER_USERNAME = "e2e.owner@manager.local";

    private E2ETenants() {
    }
}
