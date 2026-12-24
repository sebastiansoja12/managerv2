package com.warehouse.auth.application.service;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;

@FunctionalInterface
public interface TenantAccessPolicy {

    boolean allowsAccess(final TenantId tenantId, final Instant issuedAt, final boolean impersonation);
}
