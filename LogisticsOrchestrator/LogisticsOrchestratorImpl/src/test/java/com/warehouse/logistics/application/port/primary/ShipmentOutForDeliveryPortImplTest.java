package com.warehouse.logistics.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logistics.application.port.primary.command.ShipmentOutForDeliveryCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryResult;
import com.warehouse.logistics.application.port.secondary.DeliveryMissedServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentOutForDeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentOutForDeliveryDispatcher;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import com.warehouse.logistics.domain.vo.ShipmentCourierAssignment;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

class ShipmentOutForDeliveryPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber ASSIGNED = new TrackingNumber("TRK-001");
    private static final TrackingNumber FOREIGN = new TrackingNumber("TRK-002");
    private static final ShipmentId ASSIGNED_SHIPMENT_ID = new ShipmentId(100L);
    private static final ShipmentId FOREIGN_SHIPMENT_ID = new ShipmentId(200L);
    private static final SupplierId COURIER_ID = new SupplierId(11L);
    private static final DepartmentId DEPARTMENT_ID = new DepartmentId(5L);

    private final SupplierServicePort supplierServicePort = mock(SupplierServicePort.class);
    private final ShipmentOutForDeliveryServicePort shipmentOutForDeliveryServicePort =
            mock(ShipmentOutForDeliveryServicePort.class);
    private final DeliveryServicePort deliveryServicePort = mock(DeliveryServicePort.class);
    private final ProcessHubServicePort processHubServicePort = mock(ProcessHubServicePort.class);
    private final DeliveryMissedServicePort deliveryMissedServicePort = mock(DeliveryMissedServicePort.class);

    private final ShipmentOutForDeliveryPortImpl shipmentOutForDeliveryPort = new ShipmentOutForDeliveryPortImpl(
            supplierServicePort, new ShipmentOutForDeliveryDispatcher(shipmentOutForDeliveryServicePort,
            deliveryServicePort, processHubServicePort, deliveryMissedServicePort));

    @Test
    void shouldSendOutOnlyShipmentsAssignedToCurrentCourier() {
        when(supplierServicePort.findCurrentSupplier())
                .thenReturn(Optional.of(new SupplierAssignment(COURIER_ID, new VehicleId(21L))));
        when(shipmentOutForDeliveryServicePort.findShipmentId(ASSIGNED)).thenReturn(ASSIGNED_SHIPMENT_ID);
        when(shipmentOutForDeliveryServicePort.findShipmentId(FOREIGN)).thenReturn(FOREIGN_SHIPMENT_ID);
        when(deliveryServicePort.getCourierAssignment(ASSIGNED_SHIPMENT_ID)).thenReturn(
                new ShipmentCourierAssignment(ASSIGNED_SHIPMENT_ID, COURIER_ID, DEPARTMENT_ID, DEPARTMENT_ID));
        when(deliveryServicePort.getCourierAssignment(FOREIGN_SHIPMENT_ID)).thenReturn(
                new ShipmentCourierAssignment(FOREIGN_SHIPMENT_ID, new SupplierId(99L), DEPARTMENT_ID,
                        DEPARTMENT_ID));

        final ShipmentOutForDeliveryResult result = shipmentOutForDeliveryPort.sendOutForDelivery(
                new ShipmentOutForDeliveryCommand(PROCESS_ID, List.of(ASSIGNED, FOREIGN)));

        assertEquals(List.of(
                ShipmentOutForDeliveryDetail.sentOut(ASSIGNED, ASSIGNED_SHIPMENT_ID),
                ShipmentOutForDeliveryDetail.failed(FOREIGN, "Shipment 200 is not assigned to the courier")),
                result.details());
        assertFalse(result.allSentOut());
        verify(shipmentOutForDeliveryServicePort).sendOutForDelivery(ASSIGNED);
        verify(shipmentOutForDeliveryServicePort, never()).sendOutForDelivery(FOREIGN);
        verify(processHubServicePort, times(2)).registerShipmentOutForDelivery(any(ProcessCommunication.class));
    }

    @Test
    void shouldRefuseOnlyShipmentThatReachedDeliveryAttemptLimit() {
        when(supplierServicePort.findCurrentSupplier())
                .thenReturn(Optional.of(new SupplierAssignment(COURIER_ID, new VehicleId(21L))));
        when(shipmentOutForDeliveryServicePort.findShipmentId(ASSIGNED)).thenReturn(ASSIGNED_SHIPMENT_ID);
        when(shipmentOutForDeliveryServicePort.findShipmentId(FOREIGN)).thenReturn(FOREIGN_SHIPMENT_ID);
        when(deliveryServicePort.getCourierAssignment(ASSIGNED_SHIPMENT_ID)).thenReturn(
                new ShipmentCourierAssignment(ASSIGNED_SHIPMENT_ID, COURIER_ID, DEPARTMENT_ID, DEPARTMENT_ID));
        when(deliveryServicePort.getCourierAssignment(FOREIGN_SHIPMENT_ID)).thenReturn(
                new ShipmentCourierAssignment(FOREIGN_SHIPMENT_ID, COURIER_ID, DEPARTMENT_ID, DEPARTMENT_ID));
        when(deliveryMissedServicePort.isAttemptLimitReached(PROCESS_ID, FOREIGN_SHIPMENT_ID)).thenReturn(true);

        final ShipmentOutForDeliveryResult result = shipmentOutForDeliveryPort.sendOutForDelivery(
                new ShipmentOutForDeliveryCommand(PROCESS_ID, List.of(FOREIGN, ASSIGNED)));

        assertEquals(List.of(
                ShipmentOutForDeliveryDetail.failed(FOREIGN, "Shipment 200 has reached the delivery attempt limit"),
                ShipmentOutForDeliveryDetail.sentOut(ASSIGNED, ASSIGNED_SHIPMENT_ID)), result.details());
        verify(shipmentOutForDeliveryServicePort, never()).sendOutForDelivery(FOREIGN);
        verify(shipmentOutForDeliveryServicePort).sendOutForDelivery(ASSIGNED);
    }

    @Test
    void shouldFailAllShipmentsWhenCurrentUserIsNotCourier() {
        when(supplierServicePort.findCurrentSupplier()).thenReturn(Optional.empty());

        final ShipmentOutForDeliveryResult result = shipmentOutForDeliveryPort.sendOutForDelivery(
                new ShipmentOutForDeliveryCommand(PROCESS_ID, List.of(ASSIGNED)));

        assertEquals(List.of(ShipmentOutForDeliveryDetail.failed(ASSIGNED,
                ShipmentOutForDeliveryPortImpl.COURIER_NOT_FOUND)), result.details());
        verify(shipmentOutForDeliveryServicePort, never()).sendOutForDelivery(any());
    }
}
