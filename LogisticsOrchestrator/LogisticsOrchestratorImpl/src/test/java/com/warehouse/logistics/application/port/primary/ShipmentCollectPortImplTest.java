package com.warehouse.logistics.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logistics.application.port.primary.command.ShipmentCollectCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectResult;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentCollectDispatcher;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

class ShipmentCollectPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber COLLECTED = new TrackingNumber("TRK-001");
    private static final TrackingNumber FAILED = new TrackingNumber("TRK-002");
    private static final SupplierAssignment SUPPLIER = new SupplierAssignment(new SupplierId(4L), new VehicleId(9L));

    private final ShipmentCollectDispatcher shipmentCollectDispatcher = mock(ShipmentCollectDispatcher.class);
    private final SupplierServicePort supplierServicePort = mock(SupplierServicePort.class);

    private final ShipmentCollectPortImpl shipmentCollectPort = new ShipmentCollectPortImpl(
            shipmentCollectDispatcher, supplierServicePort);

    private final ShipmentCollectCommand command = new ShipmentCollectCommand(PROCESS_ID, List.of(COLLECTED, FAILED));

    private final ShipmentCollectDetail collectedDetail = new ShipmentCollectDetail(COLLECTED, new ShipmentId(100L), true, null);
    private final ShipmentCollectDetail failedDetail = new ShipmentCollectDetail(FAILED, null, false, "Shipment not found");

    private final ShipmentCollectResult collectResult = new ShipmentCollectResult(List.of(collectedDetail, failedDetail));

    @Test
    void shouldAssignScanningSupplierToCollectedShipmentsOnly() {
        when(shipmentCollectDispatcher.collect(command)).thenReturn(collectResult);
        when(supplierServicePort.findCurrentSupplier()).thenReturn(Optional.of(SUPPLIER));

        final ShipmentCollectResult result = shipmentCollectPort.collect(command);

        assertSame(collectResult, result);
        verify(shipmentCollectDispatcher).assignSupplier(PROCESS_ID, collectedDetail, SUPPLIER);
        verify(shipmentCollectDispatcher, never()).assignSupplier(PROCESS_ID, failedDetail, SUPPLIER);
    }

    @Test
    void shouldNotAssignSupplierWhenScanningUserIsNotSupplier() {
        when(shipmentCollectDispatcher.collect(command)).thenReturn(collectResult);
        when(supplierServicePort.findCurrentSupplier()).thenReturn(Optional.empty());

        shipmentCollectPort.collect(command);

        verify(shipmentCollectDispatcher, never()).assignSupplier(any(), any(), any());
    }
}
