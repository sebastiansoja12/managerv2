package com.warehouse.logistics.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.LogisticsRequest;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.application.port.secondary.DeliveryReturnServicePort;
import com.warehouse.logistics.application.service.LogisticsService;
import com.warehouse.logistics.domain.enumeration.UpdateStatus;
import com.warehouse.logistics.domain.vo.ReturnToken;

class ShipmentReturnPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("7c2d9e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f"));
    private static final ReturnToken TOKEN = new ReturnToken("12345");

    private final DeliveryReturnServicePort deliveryReturnServicePort = mock(DeliveryReturnServicePort.class);
    private final LogisticsService logisticsService = mock(LogisticsService.class);

    private final ShipmentReturnPortImpl shipmentReturnPort =
            new ShipmentReturnPortImpl(deliveryReturnServicePort, logisticsService);

    @Test
    void shouldRecordReturnAttemptsOnlyForDetailsWithoutError() {
        final ShipmentReturnCommand command = new ShipmentReturnCommand(PROCESS_ID, null, List.of());
        when(deliveryReturnServicePort.returnShipments(command)).thenReturn(new ShipmentReturnResult(List.of(
                detail("TRK-1", 1L, UpdateStatus.OK, null),
                detail("TRK-2", 2L, UpdateStatus.NOT_OK, "Wrong return token"))));

        final ShipmentReturnResult result = shipmentReturnPort.returnShipments(command);

        assertFalse(result.allSucceeded());
        assertEquals("Wrong return token", result.failureDescription());
        verify(logisticsService).save(argThat((Set<LogisticsRequest> attempts) -> attempts.size() == 1
                && attempts.iterator().next().getShipmentId().equals(new ShipmentId(1L))
                && attempts.iterator().next().getProcessType() == ProcessType.RETURN
                && TOKEN.equals(attempts.iterator().next().getReturnToken())));
    }

    @Test
    void shouldReportSuccessWhenNoDetailFailed() {
        final ShipmentReturnResult result = new ShipmentReturnResult(List.of(detail("TRK-1", 1L, UpdateStatus.OK, " ")));

        assertTrue(result.allSucceeded());
        assertEquals(null, result.failureDescription());
    }

    @Test
    void shouldTreatNotOkUpdateStatusWithoutMessageAsFailure() {
        final ShipmentReturnResult result = new ShipmentReturnResult(List.of(
                detail("TRK-1", 1L, UpdateStatus.NOT_OK, null),
                detail("TRK-2", 2L, UpdateStatus.ERROR, null)));

        assertFalse(result.allSucceeded());
        assertEquals("Return failed for at least one shipment", result.failureDescription());
        assertTrue(result.deliveryAttempts().isEmpty());
    }

    private static ShipmentReturnDetail detail(final String trackingNumber, final Long shipmentId,
                                               final UpdateStatus updateStatus, final String errorMessage) {
        return new ShipmentReturnDetail(new TrackingNumber(trackingNumber), null, new ShipmentId(shipmentId), null,
                new SupplierCode("SUP-01"), new DepartmentCode("KT1"), DeliveryStatus.RETURN, TOKEN,
                updateStatus, errorMessage);
    }
}
