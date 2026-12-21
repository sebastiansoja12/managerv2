package com.warehouse.logistics.application.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.secondary.AssignShipmentSupplierRequest;
import com.warehouse.logistics.application.port.secondary.DeliveryCollectServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import com.warehouse.logistics.domain.enumeration.CollectType;
import com.warehouse.logistics.domain.vo.CollectDetail;
import com.warehouse.logistics.domain.vo.SupplierAssignment;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class ShipmentCollectDispatcherTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber COLLECTED = new TrackingNumber("TRK-001");
    private static final TrackingNumber FAILED = new TrackingNumber("TRK-002");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(100L);
    private static final SupplierAssignment SUPPLIER = new SupplierAssignment(new SupplierId(4L), new VehicleId(9L));
    private static final AssignShipmentSupplierRequest ASSIGN_REQUEST = new AssignShipmentSupplierRequest(
            SHIPMENT_ID, SUPPLIER.supplierId(), SUPPLIER.vehicleId());

    private final DeliveryCollectServicePort deliveryCollectServicePort = mock(DeliveryCollectServicePort.class);
    private final DeliveryServicePort deliveryServicePort = mock(DeliveryServicePort.class);
    private final ProcessHubServicePort processHubServicePort = mock(ProcessHubServicePort.class);

    private final ShipmentCollectDispatcher dispatcher = new ShipmentCollectDispatcher(
            deliveryCollectServicePort, deliveryServicePort, processHubServicePort, new ObjectConvertToStringService());

    private final DeliveryCollectRequest deliveryCollectRequest = new DeliveryCollectRequest(PROCESS_ID, List.of(
            new CollectDetail(COLLECTED, CollectType.SCANNED), new CollectDetail(FAILED, CollectType.SCANNED)));

    private final ShipmentCollectDetail collectedDetail = new ShipmentCollectDetail(COLLECTED, SHIPMENT_ID, true, null, null);

    @Test
    void shouldRegisterCollectCommunicationWithProcessHub() {
        final DeliveryCollectResponse deliveryCollectResponse = new DeliveryCollectResponse(List.of(collectedDetail,
                new ShipmentCollectDetail(FAILED, null, false, null, "Shipment not found")));
        when(deliveryCollectServicePort.collect(deliveryCollectRequest)).thenReturn(deliveryCollectResponse);

        assertSame(deliveryCollectResponse, dispatcher.collect(deliveryCollectRequest));

        verify(processHubServicePort).registerDeliveryCollect(communication(PROCESS_ID, ProcessType.COLLECT,
                ServiceType.DELIVERY_OPERATION, deliveryCollectRequest.toString(),
                "DeliveryCollectResponse{collected=1, failed=1}", null));
    }

    @Test
    void shouldRegisterCollectFaultAndRethrow() {
        final IllegalStateException failure = new IllegalStateException("Delivery operation unavailable");
        when(deliveryCollectServicePort.collect(deliveryCollectRequest)).thenThrow(failure);

        assertSame(failure, assertThrows(IllegalStateException.class, () -> dispatcher.collect(deliveryCollectRequest)));

        verify(processHubServicePort).registerDeliveryCollect(communication(PROCESS_ID, ProcessType.COLLECT,
                ServiceType.DELIVERY_OPERATION, deliveryCollectRequest.toString(),
                null, "Delivery operation unavailable"));
    }

    @Test
    void shouldAssignSupplierAndRegisterCommunication() {
        dispatcher.assignSupplier(PROCESS_ID, collectedDetail, SUPPLIER);

        verify(deliveryServicePort).assignShipmentSupplier(ASSIGN_REQUEST);
        verify(processHubServicePort).registerSupplierAssignment(communication(PROCESS_ID, ProcessType.COLLECT,
                ServiceType.DELIVERY_OPERATION, "AssignShipmentSupplierRequest[shipmentId=100, supplierId=SupplierId[value=4], vehicleId=VehicleId[value=9]]",
                "AssignShipmentSupplierResponse{shipmentId=100, assigned=true}", null));
    }

    @Test
    void shouldRegisterAssignmentFaultWithoutFailingCollect() {
        doThrow(new IllegalStateException("Delivery cannot be modified"))
                .when(deliveryServicePort).assignShipmentSupplier(ASSIGN_REQUEST);

        dispatcher.assignSupplier(PROCESS_ID, collectedDetail, SUPPLIER);

        verify(processHubServicePort).registerSupplierAssignment(communication(PROCESS_ID, ProcessType.COLLECT,
                ServiceType.DELIVERY_OPERATION, "AssignShipmentSupplierRequest[shipmentId=100, supplierId=SupplierId[value=4], vehicleId=VehicleId[value=9]]",
                null, "Delivery cannot be modified"));
    }

    private static ProcessCommunication communication(final ProcessId processId,
                                                      final ProcessType processType,
                                                      final ServiceType targetService,
                                                      final String request,
                                                      final String response,
                                                      final String faultDescription) {
        return argThat(actual -> actual.startedAt() != null && actual.equals(new ProcessCommunication(processId,
                processType, targetService, actual.startedAt(), request, response, faultDescription, null)));
    }
}
