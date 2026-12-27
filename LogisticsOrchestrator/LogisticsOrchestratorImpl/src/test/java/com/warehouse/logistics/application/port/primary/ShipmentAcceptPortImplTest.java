package com.warehouse.logistics.application.port.primary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResponse;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentAcceptServicePort;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ShipmentAcceptPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber ACCEPTED = new TrackingNumber("TRK-001");
    private static final TrackingNumber FAILED = new TrackingNumber("TRK-002");

    private final ShipmentAcceptServicePort shipmentAcceptServicePort = mock(ShipmentAcceptServicePort.class);
    private final ProcessHubServicePort processHubServicePort = mock(ProcessHubServicePort.class);
    private final SupplierServicePort supplierRepository = mock(SupplierServicePort.class);

    private final ShipmentAcceptPortImpl shipmentAcceptPort = new ShipmentAcceptPortImpl(
            shipmentAcceptServicePort, processHubServicePort, supplierRepository);

    @Test
    void shouldAcceptEachShipmentAndReportFailuresPerTrackingNumber() {
        when(supplierRepository.validBySupplierCode(new SupplierCode("ABC"))).thenReturn(true);
        when(shipmentAcceptServicePort.acceptInDepartment(PROCESS_ID, ACCEPTED, new SupplierCode("ABC")))
                .thenReturn(new ShipmentId(100L));
        when(shipmentAcceptServicePort.acceptInDepartment(PROCESS_ID, FAILED, new SupplierCode("ABC")))
                .thenThrow(new IllegalStateException("Shipment cannot be accepted in department from status DELIVERY"));

        final ShipmentAcceptResponse result = shipmentAcceptPort.accept(
                new ShipmentAcceptRequest(PROCESS_ID, new SupplierCode("ABC"), List.of(ACCEPTED, FAILED)));

        assertEquals(List.of(
                ShipmentAcceptDetail.accepted(ACCEPTED, new ShipmentId(100L)),
                ShipmentAcceptDetail.failed(FAILED, "Shipment cannot be accepted in department from status DELIVERY")),
                result.details());
        assertFalse(result.allAccepted());
        verifyNoInteractions(processHubServicePort);
    }

    @Test
    void shouldRejectUnknownCourierBeforeAcceptingAnyShipment() {
        when(supplierRepository.validBySupplierCode(new SupplierCode(""))).thenReturn(false);

        final ShipmentAcceptResponse result = shipmentAcceptPort.accept(
                new ShipmentAcceptRequest(PROCESS_ID, new SupplierCode("UNKNOWN"), List.of(ACCEPTED, FAILED)));

        assertEquals(List.of(
                ShipmentAcceptDetail.failed(ACCEPTED, "Courier code is unknown or inactive"),
                ShipmentAcceptDetail.failed(FAILED, "Courier code is unknown or inactive")), result.details());
        verifyNoInteractions(shipmentAcceptServicePort);
        verify(processHubServicePort).registerShipmentAcceptance(any(ProcessCommunication.class));
    }
}
