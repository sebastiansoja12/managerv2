package com.warehouse.logistics.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResult;
import com.warehouse.logistics.application.port.secondary.AcceptShipmentInDepartmentRequest;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentAcceptServicePort;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentAcceptDispatcher;
import com.warehouse.logistics.domain.enumeration.AcceptFailureReason;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import com.warehouse.logistics.domain.vo.SupplierAssignment;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class ShipmentAcceptPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber FIRST = new TrackingNumber("TRK-001");
    private static final TrackingNumber SECOND = new TrackingNumber("TRK-002");
    private static final SupplierCode COURIER_CODE = new SupplierCode("SUP-01");
    private static final SupplierAssignment COURIER = new SupplierAssignment(new SupplierId(4L), new VehicleId(7L));

    private final ShipmentAcceptServicePort shipmentAcceptServicePort = mock(ShipmentAcceptServicePort.class);
    private final ProcessHubServicePort processHubServicePort = mock(ProcessHubServicePort.class);
    private final SupplierServicePort supplierServicePort = mock(SupplierServicePort.class);

    private final ShipmentAcceptPortImpl shipmentAcceptPort = new ShipmentAcceptPortImpl(
            new ShipmentAcceptDispatcher(shipmentAcceptServicePort, processHubServicePort,
                    new ObjectConvertToStringService()), supplierServicePort);

    @Test
    void shouldAcceptEachShipmentAndReportFailuresPerTrackingNumber() {
        when(supplierServicePort.findActiveSupplier(COURIER_CODE)).thenReturn(Optional.of(COURIER));
        when(shipmentAcceptServicePort.acceptInDepartment(fromCourier(FIRST))).thenReturn(new ShipmentId(100L));
        when(shipmentAcceptServicePort.acceptInDepartment(fromCourier(SECOND)))
                .thenThrow(new IllegalStateException("Shipment cannot be accepted in department from status DELIVERY"));

        final ShipmentAcceptResult result = shipmentAcceptPort.accept(
                new ShipmentAcceptCommand(PROCESS_ID, COURIER_CODE, List.of(FIRST, SECOND)));

        assertEquals(List.of(
                ShipmentAcceptDetail.accepted(FIRST, new ShipmentId(100L)),
                ShipmentAcceptDetail.failed(SECOND, "Shipment cannot be accepted in department from status DELIVERY")),
                result.details());
        assertFalse(result.allAccepted());
        verify(processHubServicePort, times(2)).registerShipmentAcceptance(any(ProcessCommunication.class));
    }

    @Test
    void shouldAcceptShipmentsFromAnotherDepartmentWithoutCourier() {
        when(shipmentAcceptServicePort.acceptInDepartment(new AcceptShipmentInDepartmentRequest(FIRST, null, null)))
                .thenReturn(new ShipmentId(100L));

        final ShipmentAcceptResult result = shipmentAcceptPort.accept(
                new ShipmentAcceptCommand(PROCESS_ID, null, List.of(FIRST)));

        assertTrue(result.allAccepted());
        verifyNoInteractions(supplierServicePort);
    }

    @Test
    void shouldAcceptNoShipmentWhenCourierCodeIsUnknown() {
        when(supplierServicePort.findActiveSupplier(COURIER_CODE)).thenReturn(Optional.empty());
        final ShipmentAcceptCommand command =
                new ShipmentAcceptCommand(PROCESS_ID, COURIER_CODE, List.of(FIRST, SECOND));

        final ShipmentAcceptResult result = shipmentAcceptPort.accept(command);

        assertEquals(List.of(
                ShipmentAcceptDetail.rejected(FIRST, AcceptFailureReason.COURIER_NOT_FOUND),
                ShipmentAcceptDetail.rejected(SECOND, AcceptFailureReason.COURIER_NOT_FOUND)), result.details());
        verifyNoInteractions(shipmentAcceptServicePort);
        final ArgumentCaptor<ProcessCommunication> communication = ArgumentCaptor.forClass(ProcessCommunication.class);
        verify(processHubServicePort).registerShipmentAcceptance(communication.capture());
        assertEquals(ServiceType.LOGISTICS_ORCHESTRATOR, communication.getValue().targetService());
        assertEquals(command.toString(), communication.getValue().request());
        assertEquals(AcceptFailureReason.COURIER_NOT_FOUND.message(), communication.getValue().faultDescription());
    }

    private static AcceptShipmentInDepartmentRequest fromCourier(final TrackingNumber trackingNumber) {
        return new AcceptShipmentInDepartmentRequest(trackingNumber, COURIER.supplierId(), COURIER.vehicleId());
    }
}
