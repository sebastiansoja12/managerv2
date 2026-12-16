package com.warehouse.auth.application.service;

import com.warehouse.commonassets.identificator.OperatorId;

import java.time.Instant;

@FunctionalInterface
public interface OperatorAccessPolicy {

    boolean allowsAccess(final OperatorId operatorId, final Instant issuedAt, final boolean impersonation);
}
