package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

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
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.SupplierConfigurationCommunicationEvent;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierConfigurationDto;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;

class SupplierConfigurationServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());
    private static final UserId USER_ID = new UserId(5L);

    private final SupplierConfigurationApiService supplierConfigurationApiService =
            mock(SupplierConfigurationApiService.class);
    private final OperatorContextProvider operatorContextProvider = mock(OperatorContextProvider.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final SupplierConfigurationServiceAdapter adapter = new SupplierConfigurationServiceAdapter(
            supplierConfigurationApiService, operatorContextProvider, processHubEventPublisher,
            new XmlToStringServiceImpl());

    @BeforeEach
    void setUp() {
        when(operatorContextProvider.currentContext())
                .thenReturn(Optional.of(new OperatorDetails(null, USER_ID, null)));
    }

    @Test
    void shouldLogFetchedConfiguration() {
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenReturn(Optional.of(
                new SupplierConfigurationDto(new SupplierId(9L),
                        Map.of(SupplierSetting.COPY_DEPARTMENT_CODE_FROM_DEVICE, true, SupplierSetting.REQUIRE_RETURN_SCAN, false),
                        3, 40, null, "PDF", "CREATED_AT")));

        assertThat(adapter.isDepartmentCodeCopiedFromDevice(PROCESS_ID)).isTrue();

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getTargetServiceType()).isEqualTo(ServiceType.SUPPLIER_SERVICE_MANAGEMENT);
        assertThat(event.getProcessType()).isEqualTo(ProcessType.RETURN);
        assertThat(event.getRequest()).contains("<SupplierConfigurationRequest>", "<userId>5</userId>");
        assertThat(event.getResponse().replaceAll("\\s", "")).contains("<SupplierConfigurationResponse>",
                "<supplierId>9</supplierId>",
                "<key>COPY_DEPARTMENT_CODE_FROM_DEVICE</key><value>true</value>",
                "<key>REQUIRE_RETURN_SCAN</key><value>false</value>",
                "<maxDeliveryAttempts>3</maxDeliveryAttempts>",
                "<maxShipmentsPerRoute>40</maxShipmentsPerRoute>",
                "<preferredLabelFormat>PDF</preferredLabelFormat>");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldLogEmptyResponseWhenCourierHasNoConfiguration() {
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThat(adapter.isDepartmentCodeCopiedFromDevice(PROCESS_ID)).isFalse();

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getResponse()).contains("<SupplierConfigurationResponse/>");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldLogFaultAndStopWhenConfigurationCannotBeFetched() {
        final IllegalStateException exception = new IllegalStateException("Boom");
        when(supplierConfigurationApiService.findByUserId(USER_ID)).thenThrow(exception);

        assertThatThrownBy(() -> adapter.isDepartmentCodeCopiedFromDevice(PROCESS_ID)).isSameAs(exception);

        final SupplierConfigurationCommunicationEvent event = publishedEvent();
        assertThat(event.getResponse()).isNull();
        assertThat(event.getFaultDescription()).isEqualTo("Boom");
    }

    @Test
    void shouldNotAskForConfigurationWithoutLoggedUser() {
        when(operatorContextProvider.currentContext()).thenReturn(Optional.empty());

        assertThat(adapter.isDepartmentCodeCopiedFromDevice(PROCESS_ID)).isFalse();

        verifyNoInteractions(supplierConfigurationApiService, processHubEventPublisher);
    }

    private SupplierConfigurationCommunicationEvent publishedEvent() {
        final ArgumentCaptor<SupplierConfigurationCommunicationEvent> event = ArgumentCaptor.forClass(SupplierConfigurationCommunicationEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        return event.getValue();
    }
}
