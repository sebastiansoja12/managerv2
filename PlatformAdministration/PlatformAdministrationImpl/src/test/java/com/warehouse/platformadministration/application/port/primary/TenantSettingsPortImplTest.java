package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentSettingsServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantSettingsPortImplTest {

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private static final TenantScope SCOPE = new TenantScope(TENANT_ID, new UserId(1L));

    private final TenantServicePort tenantServicePort = mock(TenantServicePort.class);

    private final TenantShipmentSettingsServicePort settingsServicePort = mock(TenantShipmentSettingsServicePort.class);

    private final TenantSettingsPort port = new TenantSettingsPortImpl(tenantServicePort, settingsServicePort);

    @Test
    void shouldReadSettingsInsideTenantScope() {
        final TenantShipmentSettings settings = new TenantShipmentSettings(Map.of("labelConfiguration", Map.of()));
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.of(SCOPE));
        when(settingsServicePort.find(SCOPE)).thenReturn(Optional.of(settings));

        assertThat(port.findShipmentSettings(TENANT_ID)).isEqualTo(settings);
    }

    @Test
    void shouldReportMissingConfigurationAsConflict() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.of(SCOPE));
        when(settingsServicePort.find(SCOPE)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> port.findShipmentSettings(TENANT_ID));
    }

    @Test
    void shouldRejectEmptySettings() {
        assertThrows(IllegalArgumentException.class,
                () -> port.updateShipmentSettings(TENANT_ID, new TenantShipmentSettings(Map.of())));
    }

    @Test
    void shouldRejectUnknownTenant() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.empty());

        assertThrows(TenantNotFoundException.class, () -> port.findShipmentSettings(TENANT_ID));
    }

    @Test
    void shouldChangePaymentsInsideTenantScope() {
        final TenantShipmentSettings settings = new TenantShipmentSettings(
                Map.of("paymentConfiguration", Map.of("paymentsEnabled", true)));
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.of(SCOPE));
        when(settingsServicePort.updatePaymentsEnabled(SCOPE, true)).thenReturn(settings);

        assertThat(port.changePayments(TENANT_ID, true)).isEqualTo(settings);
    }

    @Test
    void shouldRejectChangingPaymentsOfUnknownTenant() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.empty());

        assertThrows(TenantNotFoundException.class, () -> port.changePayments(TENANT_ID, true));
    }
}
