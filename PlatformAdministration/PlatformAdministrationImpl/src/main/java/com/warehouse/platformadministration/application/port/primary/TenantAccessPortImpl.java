package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantSessionServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantAccess;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TenantAccessPortImpl implements TenantAccessPort {

    private static final Logger log = LoggerFactory.getLogger(TenantAccessPortImpl.class);

    private final TenantServicePort tenantServicePort;

    private final TenantSessionServicePort tenantSessionServicePort;

    public TenantAccessPortImpl(final TenantServicePort tenantServicePort,
                                  final TenantSessionServicePort tenantSessionServicePort) {
        this.tenantServicePort = tenantServicePort;
        this.tenantSessionServicePort = tenantSessionServicePort;
    }

    @Override
    public TenantAccess findAccess(final TenantId tenantId) {
        requireTenant(tenantId);
        return new TenantAccess(tenantId, tenantSessionServicePort.countActiveSessions(tenantId));
    }

    @Override
    public void revokeSessions(final TenantId tenantId) {
        requireTenant(tenantId);
        tenantSessionServicePort.revokeSessions(tenantId);
        log.info("Platform owner revoked all sessions of tenant {}", tenantId.value());
    }

    private void requireTenant(final TenantId tenantId) {
        if (tenantServicePort.findScope(tenantId).isEmpty()) {
            throw new TenantNotFoundException(tenantId);
        }
    }
}
