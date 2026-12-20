package com.warehouse.organisationstructure.operatorconfiguration.application.service;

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

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.secondary.OperatorConfigurationRepository;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentConfiguration;

@ExtendWith(MockitoExtension.class)
class CurrentShipmentConfigurationUpdaterTest {

    private static final OperatorId OPERATOR_ID = OperatorId.of(10001L);

    @Mock
    private OperatorConfigurationRepository operatorConfigurationRepository;

    @Mock
    private CurrentOperatorService currentOperatorService;

    private CurrentShipmentConfigurationUpdater updater;

    @BeforeEach
    void setUp() {
        updater = new CurrentShipmentConfigurationUpdater(
                new OperatorConfigurationServiceImpl(operatorConfigurationRepository), currentOperatorService);
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OPERATOR_ID);
        when(operatorConfigurationRepository.save(any(), any())).thenAnswer(invocation -> invocation.getArgument(1));
    }

    @Test
    void shouldApplyChangeToDefaultShipmentConfigurationWhenNoneStored() {
        when(operatorConfigurationRepository.findByOperatorId(OPERATOR_ID)).thenReturn(Optional.empty());
        final AtomicReference<ShipmentConfiguration> received = new AtomicReference<>();
        final ShipmentConfiguration replacement = ShipmentConfiguration.defaultConfiguration();
        final UnaryOperator<ShipmentConfiguration> change = current -> {
            received.set(current);
            return replacement;
        };

        final OperatorConfiguration result = updater.update(change);

        assertThat(received.get()).isEqualToComparingFieldByFieldRecursively(
                OperatorConfiguration.defaultFor(false, false, false).getShipmentConfiguration());
        assertThat(result.getShipmentConfiguration()).isSameAs(replacement);
        verify(operatorConfigurationRepository).save(eq(OPERATOR_ID), any());
    }

    @Test
    void shouldApplyChangeToStoredShipmentConfiguration() {
        final OperatorConfiguration stored = OperatorConfiguration.defaultFor(true, true, true);
        when(operatorConfigurationRepository.findByOperatorId(OPERATOR_ID)).thenReturn(Optional.of(stored));
        final AtomicReference<ShipmentConfiguration> received = new AtomicReference<>();
        final ShipmentConfiguration replacement = ShipmentConfiguration.defaultConfiguration();
        final UnaryOperator<ShipmentConfiguration> change = current -> {
            received.set(current);
            return replacement;
        };

        final OperatorConfiguration result = updater.update(change);

        assertThat(received.get()).isSameAs(stored.getShipmentConfiguration());
        assertThat(result.getShipmentConfiguration()).isSameAs(replacement);
        assertThat(result.getFeatures()).isEqualTo(stored.getFeatures());
        assertThat(result.getDeliveryTimeConfiguration()).isSameAs(stored.getDeliveryTimeConfiguration());
        verify(operatorConfigurationRepository).save(eq(OPERATOR_ID), any());
    }
}
