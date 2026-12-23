package com.warehouse.auth.application.service;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;

@FunctionalInterface
public interface OperatorAccessPolicy {

    boolean allowsAccess(final TenantId operatorId, final Instant issuedAt, final boolean impersonation);
}
