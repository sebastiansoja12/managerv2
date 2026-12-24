package com.warehouse.auth.application.service;

import com.warehouse.auth.application.port.secondary.TenantSessionRepository;
import com.warehouse.auth.application.port.secondary.TenantStatusServicePort;
import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class TenantAccessPolicyImpl implements TenantAccessPolicy {

    private final TenantStatusServicePort tenantStatusServicePort;

    private final TenantSessionRepository tenantSessionRepository;

    public TenantAccessPolicyImpl(final TenantStatusServicePort tenantStatusServicePort,
                                    final TenantSessionRepository tenantSessionRepository) {
        this.tenantStatusServicePort = tenantStatusServicePort;
        this.tenantSessionRepository = tenantSessionRepository;
    }

    @Override
    public boolean allowsAccess(final TenantId tenantId, final Instant issuedAt, final boolean impersonation) {
        if (tenantId == null) {
            return true;
        }
        if (!impersonation && !tenantStatusServicePort.isActive(tenantId)) {
            return false;
        }
        return tenantSessionRepository.findSessionsRevokedAt(tenantId)
                .map(revokedAt -> issuedAt != null && !issuedAt.isBefore(revokedAt.truncatedTo(ChronoUnit.SECONDS)))
                .orElse(true);
    }
}
