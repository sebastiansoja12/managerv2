package com.warehouse.organisationstructure.tenant.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

class TenantFactoryTest {

    private static final Instant NOW = Instant.parse("2026-12-21T09:00:00Z");

    private final TenantFactory factory = new TenantFactory(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldCreateActiveTenantWithClockTimestamps() {
        final Tenant tenant = factory.create(TenantTestFixtures.TENANT_ID, TenantTestFixtures.details(),
                TenantTestFixtures.provisioningDetails());

        final TenantSnapshot snapshot = tenant.snapshot();
        assertEquals(TenantStatus.ACTIVE, snapshot.status());
        assertEquals(NOW, snapshot.createdAt());
        assertEquals(NOW, snapshot.updatedAt());
        assertNull(snapshot.registeringUserId());
        assertEquals(TenantTestFixtures.TENANT_ID, snapshot.tenantId());
        assertEquals(TenantTestFixtures.details(), tenant.state().details());
    }
}
