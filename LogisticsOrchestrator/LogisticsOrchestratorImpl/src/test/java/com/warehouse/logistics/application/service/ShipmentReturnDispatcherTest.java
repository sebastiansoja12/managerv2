package com.warehouse.logistics.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.exception.ProcessException;
import com.warehouse.commonassets.exception.ProcessFailureDetails;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.application.port.secondary.DeliveryReturnServicePort;
import com.warehouse.logistics.domain.enumeration.UpdateStatus;
import com.warehouse.logistics.domain.vo.ReturnToken;

class ShipmentReturnDispatcherTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("7c2d9e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f"));
    private static final ReturnToken TOKEN = new ReturnToken("482913");

    private final DeliveryReturnServicePort deliveryReturnServicePort = mock(DeliveryReturnServicePort.class);
    private final ShipmentReturnDispatcher dispatcher = new ShipmentReturnDispatcher(deliveryReturnServicePort);

    @Test
    void shouldReturnDeliveryOperationResult() {
        final ShipmentReturnCommand command = command(item("TRK-1"), item("TRK-2"));
        final ShipmentReturnResult result = new ShipmentReturnResult(List.of(
                detail("TRK-1", UpdateStatus.OK, null),
                detail("TRK-2", UpdateStatus.NOT_OK, "Wrong return token")));
        when(deliveryReturnServicePort.returnShipments(command)).thenReturn(result);

        assertSame(result, dispatcher.dispatch(command));
    }

    @Test
    void shouldFailAllItemsWhenDeliveryOperationFails() {
        final ShipmentReturnCommand command = command(item("TRK-1"));
        when(deliveryReturnServicePort.returnShipments(command)).thenThrow(new IllegalStateException("Boom"));

        final ShipmentReturnResult result = dispatcher.dispatch(command);

        assertEquals(1, result.details().size());
        assertEquals(new TrackingNumber("TRK-1"), result.details().getFirst().trackingNumber());
        assertEquals(UpdateStatus.NOT_OK, result.details().getFirst().updateStatus());
        assertEquals("Boom", result.details().getFirst().errorMessage());
        assertTrue(result.failureDescription().contains("Boom"));
    }

    @Test
    void shouldStopProcessWhenDeliveryOperationThrowsProcessException() {
        final ShipmentReturnCommand command = command(item("TRK-1"));
        final ProcessException processException = new ProcessException(ProcessFailureDetails.now(PROCESS_ID,
                "LOGISTICS_ORCHESTRATOR", "DELIVERY_OPERATION", "Wrong delivery status SENDER for shipment TRK-1"));
        when(deliveryReturnServicePort.returnShipments(command)).thenThrow(processException);

        assertSame(processException, assertThrows(ProcessException.class, () -> dispatcher.dispatch(command)));
    }

    private static ShipmentReturnCommand command(final ShipmentReturnItem... items) {
        return new ShipmentReturnCommand(PROCESS_ID, null, List.of(items));
    }

    private static ShipmentReturnItem item(final String trackingNumber) {
        return new ShipmentReturnItem(new TrackingNumber(trackingNumber), new DepartmentCode("KT1"),
                new SupplierCode("SUP-01"), DeliveryStatus.RETURN, TOKEN);
    }

    private static ShipmentReturnDetail detail(final String trackingNumber, final UpdateStatus updateStatus,
                                               final String errorMessage) {
        return new ShipmentReturnDetail(new TrackingNumber(trackingNumber), null, new ShipmentId(1L), null,
                new SupplierCode("SUP-01"), new DepartmentCode("KT1"), DeliveryStatus.RETURN, TOKEN,
                updateStatus, errorMessage);
    }
}
