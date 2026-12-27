package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.AcceptShipmentInDepartmentRequestDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ShipmentAcceptanceCommunicationEvent;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShipmentAcceptServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(
            UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-001");
    private static final SupplierCode DELIVERING_SUPPLIER_CODE = new SupplierCode("COURIER-7");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(100L);

    private final ShipmentLogisticsApiService shipmentLogisticsApiService = mock(ShipmentLogisticsApiService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final ObjectConvertToStringService objectConvertToStringService = mock(ObjectConvertToStringService.class);
    private final ShipmentAcceptServiceAdapter adapter = new ShipmentAcceptServiceAdapter(
            shipmentLogisticsApiService, processHubEventPublisher, objectConvertToStringService);

    @Test
    void shouldPublishSuccessfulShipmentAcceptanceToProcessLog() {
        when(objectConvertToStringService.convertToString(
                new AcceptShipmentInDepartmentRequestDto(TRACKING_NUMBER, DELIVERING_SUPPLIER_CODE)))
                .thenReturn("accept request");
        when(shipmentLogisticsApiService.acceptShipmentInDepartment(TRACKING_NUMBER, DELIVERING_SUPPLIER_CODE))
                .thenReturn(new ShipmentDetailsDto(SHIPMENT_ID, ShipmentStatus.ACCEPTED, null, BigDecimal.ONE));

        final ShipmentId result = adapter.acceptInDepartment(PROCESS_ID, TRACKING_NUMBER, DELIVERING_SUPPLIER_CODE);

        assertEquals(SHIPMENT_ID, result);
        verify(processHubEventPublisher).publish(any(ShipmentAcceptanceCommunicationEvent.class));
    }

    @Test
    void shouldPublishFailedShipmentAcceptanceToProcessLogAndRethrow() {
        when(objectConvertToStringService.convertToString(
                new AcceptShipmentInDepartmentRequestDto(TRACKING_NUMBER, DELIVERING_SUPPLIER_CODE)))
                .thenReturn("accept request");
        when(shipmentLogisticsApiService.acceptShipmentInDepartment(TRACKING_NUMBER, DELIVERING_SUPPLIER_CODE))
                .thenThrow(new IllegalStateException("Shipment cannot be accepted"));

        assertThrows(IllegalStateException.class,
                () -> adapter.acceptInDepartment(PROCESS_ID, TRACKING_NUMBER, DELIVERING_SUPPLIER_CODE));

        verify(processHubEventPublisher).publish(any(ShipmentAcceptanceCommunicationEvent.class));
    }
}
