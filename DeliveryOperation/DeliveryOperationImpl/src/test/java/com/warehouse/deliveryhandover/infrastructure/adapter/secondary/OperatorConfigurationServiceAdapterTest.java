package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.OperatorConfigurationRequestDto;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentDeliveryConfigurationDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.OperatorConfigurationCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class OperatorConfigurationServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());

    private final OperatorConfigurationApiService operatorConfigurationApiService =
            mock(OperatorConfigurationApiService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final OperatorConfigurationServiceAdapter adapter =
            new OperatorConfigurationServiceAdapter(operatorConfigurationApiService, processHubEventPublisher,
                    new ObjectConvertToStringService());

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldReadFlagFromDeliveryConfiguration(final boolean required) {
        when(operatorConfigurationApiService.getCurrentShipmentConfiguration()).thenReturn(configuration(
                new ShipmentDeliveryConfigurationDto(required, null, 3, false, false, false)));

        assertThat(adapter.getReceiverPolicy().handoverToken()).isEqualTo(required);
    }

    @Test
    void shouldReadNeighbourAndSafePlaceFlagsFromDeliveryConfiguration() {
        when(operatorConfigurationApiService.getCurrentShipmentConfiguration()).thenReturn(configuration(
                new ShipmentDeliveryConfigurationDto(false, null, 3, true, false, false)));

        assertThat(adapter.getReceiverPolicy()).isEqualTo(new ReceiverPolicy(false, true, false));
    }

    @Test
    void shouldNotRequireTokenWhenOperatorHasNoShipmentConfiguration() {
        when(operatorConfigurationApiService.getCurrentShipmentConfiguration()).thenReturn(null);

        assertThat(adapter.getReceiverPolicy()).isEqualTo(ReceiverPolicy.none());
    }

    @Test
    void shouldNotRequireTokenWhenDeliveryConfigurationIsMissing() {
        when(operatorConfigurationApiService.getCurrentShipmentConfiguration()).thenReturn(configuration(null));

        assertThat(adapter.getReceiverPolicy()).isEqualTo(ReceiverPolicy.none());
    }

    @Test
    void shouldNotSwallowFailureToReadConfiguration() {
        when(operatorConfigurationApiService.getCurrentShipmentConfiguration())
                .thenThrow(new IllegalStateException("database down"));

        assertThatThrownBy(adapter::getReceiverPolicy).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldLogFetchedConfigurationInHandoverProcess() {
        when(operatorConfigurationApiService.getCurrentShipmentConfiguration()).thenReturn(configuration(
                new ShipmentDeliveryConfigurationDto(true, null, 3, false, false, false)));

        assertThat(adapter.getReceiverPolicy(PROCESS_ID).handoverToken()).isTrue();

        final OperatorConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getProcessLogId()).isEqualTo(PROCESS_ID);
        assertThat(event.getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getTargetServiceType()).isEqualTo(ServiceType.ORGANISATION_STRUCTURE);
        assertThat(event.getProcessType()).isEqualTo(ProcessType.HANDOVER);
        assertThat(event.getRequest()).isEqualTo(new OperatorConfigurationRequestDto(PROCESS_ID).toString());
        assertThat(event.getResponse()).contains("requireHandoverToken=true");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldLogFaultAndStopWhenConfigurationCannotBeFetched() {
        final IllegalStateException exception = new IllegalStateException("database down");
        when(operatorConfigurationApiService.getCurrentShipmentConfiguration()).thenThrow(exception);

        assertThatThrownBy(() -> adapter.getReceiverPolicy(PROCESS_ID)).isSameAs(exception);

        final OperatorConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getResponse()).isNull();
        assertThat(event.getFaultDescription()).isEqualTo("database down");
    }

    @Test
    void shouldNotLogConfigurationReadOutsideProcess() {
        adapter.getReceiverPolicy();

        verifyNoInteractions(processHubEventPublisher);
    }

    private OperatorConfigurationCommunicationEvent publishedEvent() {
        final ArgumentCaptor<OperatorConfigurationCommunicationEvent> event =
                ArgumentCaptor.forClass(OperatorConfigurationCommunicationEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        return event.getValue();
    }

    private ShipmentConfigurationDto configuration(final ShipmentDeliveryConfigurationDto deliveryConfiguration) {
        return new ShipmentConfigurationDto(null, null, null, null, null, null, deliveryConfiguration, null, null,
                null, null);
    }
}
