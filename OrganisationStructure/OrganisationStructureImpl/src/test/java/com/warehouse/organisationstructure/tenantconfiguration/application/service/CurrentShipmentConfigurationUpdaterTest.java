package com.warehouse.organisationstructure.tenantconfiguration.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.auth.CurrentTenantService;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.TenantConfigurationRepository;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentConfiguration;

@ExtendWith(MockitoExtension.class)
class CurrentShipmentConfigurationUpdaterTest {

    private static final TenantId TENANT_ID = TenantId.of(10001L);

    @Mock
    private TenantConfigurationRepository tenantConfigurationRepository;

    @Mock
    private CurrentTenantService currentTenantService;

    private CurrentShipmentConfigurationUpdater updater;

    @BeforeEach
    void setUp() {
        updater = new CurrentShipmentConfigurationUpdater(
                new TenantConfigurationServiceImpl(tenantConfigurationRepository), currentTenantService);
        when(currentTenantService.getCurrentTenantId()).thenReturn(TENANT_ID);
        when(tenantConfigurationRepository.save(any(), any())).thenAnswer(invocation -> invocation.getArgument(1));
    }

    @Test
    void shouldApplyChangeToDefaultShipmentConfigurationWhenNoneStored() {
        when(tenantConfigurationRepository.findByTenantId(TENANT_ID)).thenReturn(Optional.empty());
        final AtomicReference<ShipmentConfiguration> received = new AtomicReference<>();
        final ShipmentConfiguration replacement = ShipmentConfiguration.defaultConfiguration();
        final UnaryOperator<ShipmentConfiguration> change = current -> {
            received.set(current);
            return replacement;
        };

        final TenantConfiguration result = updater.update(change);

        assertThat(received.get()).isEqualToComparingFieldByFieldRecursively(
                TenantConfiguration.defaultFor(false, false, false).getShipmentConfiguration());
        assertThat(result.getShipmentConfiguration()).isSameAs(replacement);
        verify(tenantConfigurationRepository).save(eq(TENANT_ID), any());
    }

    @Test
    void shouldApplyChangeToStoredShipmentConfiguration() {
        final TenantConfiguration stored = TenantConfiguration.defaultFor(true, true, true);
        when(tenantConfigurationRepository.findByTenantId(TENANT_ID)).thenReturn(Optional.of(stored));
        final AtomicReference<ShipmentConfiguration> received = new AtomicReference<>();
        final ShipmentConfiguration replacement = ShipmentConfiguration.defaultConfiguration();
        final UnaryOperator<ShipmentConfiguration> change = current -> {
            received.set(current);
            return replacement;
        };

        final TenantConfiguration result = updater.update(change);

        assertThat(received.get()).isSameAs(stored.getShipmentConfiguration());
        assertThat(result.getShipmentConfiguration()).isSameAs(replacement);
        assertThat(result.getFeatures()).isEqualTo(stored.getFeatures());
        assertThat(result.getDeliveryTimeConfiguration()).isSameAs(stored.getDeliveryTimeConfiguration());
        verify(tenantConfigurationRepository).save(eq(TENANT_ID), any());
    }
}
