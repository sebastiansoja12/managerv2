package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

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
import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.deliveryhandover.domain.vo.SupplierConfigRequirements;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.SupplierConfigurationRequestDto;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.exception.SupplierConfigurationNotFoundException;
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
                        Map.of(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, true, SupplierSetting.REQUIRE_DELIVERY_SCAN, false,
                                SupplierSetting.REQUIRE_PROOF_OF_DELIVERY, false),
                        3, 40, null, "PDF", "CREATED_AT")));

        assertThat(adapter.getSupplierConfigRequirements(PROCESS_ID))
                .isEqualTo(new SupplierConfigRequirements(true, false, false, false));

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getTargetServiceType()).isEqualTo(ServiceType.SUPPLIER_SERVICE_MANAGEMENT);
        assertThat(event.getProcessType()).isEqualTo(ProcessType.HANDOVER);
        assertThat(event.getRequest())
                .isEqualTo(new SupplierConfigurationRequestDto(USER_ID).toString());
        assertThat(event.getResponse()).contains("REQUIRE_RECIPIENT_SIGNATURE=true");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldReadDeliveryScanSkipInvalidShipmentsAndProofOfDelivery() {
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenReturn(Optional.of(
                new SupplierConfigurationDto(new SupplierId(9L),
                        Map.of(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, false, SupplierSetting.REQUIRE_DELIVERY_SCAN, true,
                                SupplierSetting.SKIP_INVALID_SHIPMENTS, true,
                                SupplierSetting.REQUIRE_PROOF_OF_DELIVERY, true),
                        3, 40, null, "PDF", "CREATED_AT")));

        assertThat(adapter.getSupplierConfigRequirements(PROCESS_ID))
                .isEqualTo(new SupplierConfigRequirements(false, true, true, true));
    }

    @Test
    void shouldLogEmptyResponseAndStopWhenCourierHasNoConfiguration() {
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.getSupplierConfigRequirements(PROCESS_ID))
                .isInstanceOf(SupplierConfigurationNotFoundException.class);

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getResponse()).isEqualTo("null");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldLogFaultAndStopWhenConfigurationCannotBeFetched() {
        final IllegalStateException exception = new IllegalStateException("Boom");
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenThrow(exception);

        assertThatThrownBy(() -> adapter.getSupplierConfigRequirements(PROCESS_ID)).isSameAs(exception);

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getResponse()).isNull();
        assertThat(event.getFaultDescription()).isEqualTo("Boom");
    }

    @Test
    void shouldNotAskForConfigurationWithoutLoggedUser() {
        when(operatorContextProvider.currentContext()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.getSupplierConfigRequirements(PROCESS_ID))
                .isInstanceOf(SupplierConfigurationNotFoundException.class);

        verifyNoInteractions(supplierConfigurationApiService, processHubEventPublisher);
    }

    private SupplierConfigurationCommunicationEvent publishedEvent() {
        final ArgumentCaptor<SupplierConfigurationCommunicationEvent> event = ArgumentCaptor.forClass(SupplierConfigurationCommunicationEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        return event.getValue();
    }
}
