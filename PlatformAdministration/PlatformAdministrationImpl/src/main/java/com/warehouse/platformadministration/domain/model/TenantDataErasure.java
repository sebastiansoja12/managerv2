package com.warehouse.platformadministration.domain.model;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.exception.TenantDataErasureNotAllowedException;
import com.warehouse.platformadministration.domain.vo.TenantProfile;

import java.time.Instant;

public record TenantDataErasure(Long id,
                                  TenantId tenantId,
                                  String requestedBy,
                                  Instant executedAt,
                                  int usersAnonymized,
                                  int couriersAnonymized,
                                  int devicesRetired) {

    public static final String TENANT_ACTIVE = "TENANT_ACTIVE";

    public static final String CONFIRMATION_MISMATCH = "CONFIRMATION_MISMATCH";

    public static void verify(final TenantProfile tenant, final String confirmation) {
        if (!tenant.blocked()) {
            throw new TenantDataErasureNotAllowedException(TENANT_ACTIVE,
                    "Tenant must be blocked before its data can be erased");
        }
        if (confirmation == null || !confirmation.trim().equals(tenant.companyName())) {
            throw new TenantDataErasureNotAllowedException(CONFIRMATION_MISMATCH,
                    "Confirmation must match the tenant company name");
        }
    }

    public static TenantDataErasure completed(final TenantId tenantId,
                                                final String requestedBy,
                                                final Instant executedAt,
                                                final int usersAnonymized,
                                                final int couriersAnonymized,
                                                final int devicesRetired) {
        return new TenantDataErasure(null, tenantId, requestedBy, executedAt, usersAnonymized,
                couriersAnonymized, devicesRetired);
    }
}
