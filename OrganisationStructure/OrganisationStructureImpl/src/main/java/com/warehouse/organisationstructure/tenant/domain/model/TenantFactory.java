package com.warehouse.organisationstructure.tenant.domain.model;

import java.time.Clock;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantProvisioningDetails;

public class TenantFactory {

    private final Clock clock;

    public TenantFactory(final Clock clock) {
        this.clock = clock;
    }

    public Tenant create(final TenantId tenantId,
                           final TenantDetails details,
                           final TenantProvisioningDetails provisioningDetails) {
        return Tenant.issue(tenantId, details, provisioningDetails, clock.instant());
    }
}
