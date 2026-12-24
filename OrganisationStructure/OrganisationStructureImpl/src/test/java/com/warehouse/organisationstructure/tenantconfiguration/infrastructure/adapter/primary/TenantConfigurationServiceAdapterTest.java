package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPort;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantConfigurationServiceAdapterTest {

    @Test
    void shouldAllowReturnsWhenCurrentTenantSupportsThem() {
        final TenantConfigurationPort tenantConfigurationPort = mock(TenantConfigurationPort.class);
        when(tenantConfigurationPort.getCurrent()).thenReturn(Optional.of(TenantTestFixtures.configuration()));
        final TenantConfigurationServiceAdapter adapter = new TenantConfigurationServiceAdapter(tenantConfigurationPort);

        final boolean supportsReturns = adapter.getCurrentFeatures().contains(Feature.RETURN_SHIPMENTS);

        assertTrue(supportsReturns);
    }

    @Test
    void shouldDenyReturnsWhenCurrentTenantDoesNotSupportThem() {
        final TenantConfigurationPort tenantConfigurationPort = mock(TenantConfigurationPort.class);
        when(tenantConfigurationPort.getCurrent()).thenReturn(Optional.of(TenantConfiguration.defaultFor(false, false, false)));
        final TenantConfigurationServiceAdapter adapter = new TenantConfigurationServiceAdapter(tenantConfigurationPort);

        final boolean supportsReturns = adapter.getCurrentFeatures().contains(Feature.RETURN_SHIPMENTS);

        assertFalse(supportsReturns);
    }

    @Test
    void shouldDenyReturnsWhenConfigurationIsMissing() {
        final TenantConfigurationPort tenantConfigurationPort = mock(TenantConfigurationPort.class);
        when(tenantConfigurationPort.getCurrent()).thenReturn(Optional.empty());
        final TenantConfigurationServiceAdapter adapter = new TenantConfigurationServiceAdapter(tenantConfigurationPort);

        final boolean supportsReturns = adapter.getCurrentFeatures().contains(Feature.RETURN_SHIPMENTS);

        assertFalse(supportsReturns);
    }
}
