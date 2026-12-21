package com.warehouse.logistics.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentCollectDispatcher;
import com.warehouse.logistics.application.service.ShipmentCollectValidationService;
import com.warehouse.logistics.domain.enumeration.CollectType;
import com.warehouse.logistics.domain.validator.TrackingNumberValidator;
import com.warehouse.logistics.domain.vo.CollectDetail;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

class ShipmentCollectPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber COLLECTED = new TrackingNumber("TRK-001");
    private static final TrackingNumber FAILED = new TrackingNumber("TRK-002");
    private static final SupplierAssignment SUPPLIER = new SupplierAssignment(new SupplierId(4L), new VehicleId(9L));

    private final ShipmentCollectDispatcher shipmentCollectDispatcher = mock(ShipmentCollectDispatcher.class);
    private final SupplierServicePort supplierServicePort = mock(SupplierServicePort.class);

    private final ShipmentCollectPortImpl shipmentCollectPort = new ShipmentCollectPortImpl(
            shipmentCollectDispatcher, supplierServicePort,
            new ShipmentCollectValidationService(new TrackingNumberValidator()));

    private final ShipmentCollectDetail collectedDetail = new ShipmentCollectDetail(COLLECTED, new ShipmentId(100L), true, null, null);
    private final ShipmentCollectDetail failedDetail = new ShipmentCollectDetail(FAILED, null, false, null, "Shipment not found");

    private final DeliveryCollectRequest deliveryCollectRequest =
            new DeliveryCollectRequest(PROCESS_ID, List.of(
            new CollectDetail(COLLECTED, CollectType.SCANNED), new CollectDetail(FAILED, CollectType.SCANNED)));
    private final DeliveryCollectResponse deliveryCollectResponse =
            new DeliveryCollectResponse(List.of(collectedDetail, failedDetail));

    @Test
    void shouldAssignScanningSupplierToCollectedShipmentsOnly() {
        when(shipmentCollectDispatcher.collect(deliveryCollectRequest)).thenReturn(deliveryCollectResponse);
        when(supplierServicePort.findCurrentSupplier()).thenReturn(Optional.of(SUPPLIER));

        final DeliveryCollectResponse response = shipmentCollectPort.collect(deliveryCollectRequest);

        assertEquals(deliveryCollectResponse, response);
        verify(shipmentCollectDispatcher).assignSupplier(PROCESS_ID, collectedDetail, SUPPLIER);
        verify(shipmentCollectDispatcher, never()).assignSupplier(PROCESS_ID, failedDetail, SUPPLIER);
    }

    @Test
    void shouldNotAssignSupplierWhenScanningUserIsNotSupplier() {
        when(shipmentCollectDispatcher.collect(deliveryCollectRequest)).thenReturn(deliveryCollectResponse);
        when(supplierServicePort.findCurrentSupplier()).thenReturn(Optional.empty());

        shipmentCollectPort.collect(deliveryCollectRequest);

        verify(shipmentCollectDispatcher, never()).assignSupplier(any(), any(), any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void shouldRejectOnlyShipmentWithoutTrackingNumber(final String value) {
        final TrackingNumber missing = new TrackingNumber(value);
        final CollectDetail valid = new CollectDetail(COLLECTED, CollectType.SCANNED);
        when(shipmentCollectDispatcher.collect(new DeliveryCollectRequest(PROCESS_ID, List.of(valid))))
                .thenReturn(new DeliveryCollectResponse(List.of(collectedDetail)));
        when(supplierServicePort.findCurrentSupplier()).thenReturn(Optional.empty());

        final DeliveryCollectResponse response = shipmentCollectPort.collect(new DeliveryCollectRequest(PROCESS_ID,
                List.of(new CollectDetail(missing, CollectType.SCANNED), valid)));

        assertEquals(List.of(collectedDetail,
                new ShipmentCollectDetail(missing, null, false, "MISSING_TRACKING_NUMBER", "Tracking number is required")), response.details());
    }

    @Test
    void shouldNotDispatchWhenNoShipmentHasTrackingNumber() {
        final TrackingNumber missing = new TrackingNumber(null);

        final DeliveryCollectResponse response = shipmentCollectPort.collect(new DeliveryCollectRequest(PROCESS_ID,
                List.of(new CollectDetail(missing, CollectType.SCANNED))));

        assertEquals(List.of(new ShipmentCollectDetail(missing, null, false, "MISSING_TRACKING_NUMBER", "Tracking number is required")),
                response.details());
        verifyNoInteractions(shipmentCollectDispatcher, supplierServicePort);
    }
}
