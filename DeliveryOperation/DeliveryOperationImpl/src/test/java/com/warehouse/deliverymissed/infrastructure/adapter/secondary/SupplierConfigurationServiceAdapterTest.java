package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.api.SupplierConfigurationRequestDto;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.exception.SupplierConfigurationNotFoundException;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.SupplierConfigurationCommunicationEvent;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierConfigurationDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class SupplierConfigurationServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());
    private static final UserId USER_ID = new UserId(5L);

    private final SupplierConfigurationApiService supplierConfigurationApiService =
            mock(SupplierConfigurationApiService.class);
    private final OperatorContextProvider operatorContextProvider = mock(OperatorContextProvider.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final SupplierConfigurationServiceAdapter adapter = new SupplierConfigurationServiceAdapter(
            supplierConfigurationApiService, operatorContextProvider, processHubEventPublisher,
            new ObjectConvertToStringService());

    @BeforeEach
    void setUp() {
        when(operatorContextProvider.currentContext())
                .thenReturn(Optional.of(new OperatorDetails(null, USER_ID, null)));
    }

    @Test
    void shouldLogFetchedConfiguration() {
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenReturn(Optional.of(
                new SupplierConfigurationDto(new SupplierId(9L),
                        Map.of(), 2, 40, null, "PDF", "CREATED_AT")));

        assertThat(adapter.getMaxDeliveryAttempts(PROCESS_ID, ProcessType.MISS)).isEqualTo(2);

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getTargetServiceType()).isEqualTo(ServiceType.SUPPLIER_SERVICE_MANAGEMENT);
        assertThat(event.getProcessType()).isEqualTo(ProcessType.MISS);
        assertThat(event.getRequest())
                .isEqualTo(new SupplierConfigurationRequestDto(USER_ID).toString());
        assertThat(event.getResponse()).contains("maxDeliveryAttempts=2");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldLogEmptyResponseAndStopWhenCourierHasNoConfiguration() {
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.getMaxDeliveryAttempts(PROCESS_ID, ProcessType.MISS))
                .isInstanceOf(SupplierConfigurationNotFoundException.class);

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getResponse()).isEqualTo("null");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldLogFaultAndStopWhenConfigurationCannotBeFetched() {
        final IllegalStateException exception = new IllegalStateException("Boom");
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenThrow(exception);

        assertThatThrownBy(() -> adapter.getMaxDeliveryAttempts(PROCESS_ID, ProcessType.MISS)).isSameAs(exception);

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getResponse()).isNull();
        assertThat(event.getFaultDescription()).isEqualTo("Boom");
    }

    @Test
    void shouldNotAskForConfigurationWithoutLoggedUser() {
        when(operatorContextProvider.currentContext()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.getMaxDeliveryAttempts(PROCESS_ID, ProcessType.MISS))
                .isInstanceOf(SupplierConfigurationNotFoundException.class);

        verifyNoInteractions(supplierConfigurationApiService, processHubEventPublisher);
    }

    private SupplierConfigurationCommunicationEvent publishedEvent() {
        final ArgumentCaptor<SupplierConfigurationCommunicationEvent> event = ArgumentCaptor.forClass(SupplierConfigurationCommunicationEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        return event.getValue();
    }
}
