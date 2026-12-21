package com.warehouse.logistics.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.application.service.LogisticsService;
import com.warehouse.logistics.application.service.ShipmentReturnDispatcher;
import com.warehouse.logistics.domain.enumeration.UpdateStatus;
import com.warehouse.logistics.domain.vo.ReturnToken;

class ShipmentReturnPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("7c2d9e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f"));
    private static final ReturnToken TOKEN = new ReturnToken("12345");

    private final ShipmentReturnDispatcher shipmentReturnDispatcher = mock(ShipmentReturnDispatcher.class);

    private final LogisticsService logisticsService = mock(LogisticsService.class);

    private final ShipmentReturnPortImpl shipmentReturnPort =
            new ShipmentReturnPortImpl(shipmentReturnDispatcher, logisticsService);

    @Test
    void shouldRecordReturnAttemptsOnlyForDetailsWithoutError() {
        final ShipmentReturnCommand command = new ShipmentReturnCommand(PROCESS_ID, null, List.of(item("TRK-1", TOKEN)));
        when(shipmentReturnDispatcher.dispatch(command)).thenReturn(new ShipmentReturnResult(List.of(
                detail("TRK-1", 1L, UpdateStatus.OK, null),
                detail("TRK-2", 2L, UpdateStatus.NOT_OK, "Wrong return token"))));

        final ShipmentReturnResult result = shipmentReturnPort.returnShipments(command);

        assertFalse(result.allSucceeded());
        assertEquals("Wrong return token", result.failureDescription());
        verifyRecordedReturnAttempt(new ShipmentId(1L));
    }

    @Test
    void shouldRejectItemWithoutReturnTokenWithoutDispatchingIt() {
        final ShipmentReturnCommand command = new ShipmentReturnCommand(PROCESS_ID, null,
                List.of(item("TRK-1", null), item("TRK-2", new ReturnToken(" "))));

        final ShipmentReturnResult result = shipmentReturnPort.returnShipments(command);

        assertEquals(2, result.details().size());
        assertTrue(result.details().stream().allMatch(detail -> detail.updateStatus() == UpdateStatus.NOT_OK
                && ShipmentReturnPortImpl.RETURN_TOKEN_REQUIRED.equals(detail.errorMessage())));
        assertEquals(new TrackingNumber("TRK-1"), result.details().getFirst().trackingNumber());
        verify(shipmentReturnDispatcher, never()).dispatch(any());
        verify(logisticsService).save(Set.of());
    }

    @Test
    void shouldDispatchOnlyItemsWithReturnToken() {
        final ShipmentReturnItem withToken = item("TRK-1", TOKEN);
        final ShipmentReturnItem withoutToken = item("TRK-2", null);
        final ShipmentReturnCommand command = new ShipmentReturnCommand(PROCESS_ID, null,
                List.of(withToken, withoutToken));
        final ShipmentReturnCommand dispatched = new ShipmentReturnCommand(PROCESS_ID, null, List.of(withToken));
        when(shipmentReturnDispatcher.dispatch(dispatched)).thenReturn(new ShipmentReturnResult(List.of(
                detail("TRK-1", 1L, UpdateStatus.OK, null))));

        final ShipmentReturnResult result = shipmentReturnPort.returnShipments(command);

        assertEquals(List.of(new TrackingNumber("TRK-1"), new TrackingNumber("TRK-2")), result.details().stream()
                .map(ShipmentReturnDetail::trackingNumber).toList());
        assertEquals(UpdateStatus.OK, result.details().get(0).updateStatus());
        assertEquals(ShipmentReturnPortImpl.RETURN_TOKEN_REQUIRED, result.details().get(1).errorMessage());
        verifyRecordedReturnAttempt(new ShipmentId(1L));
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
    }

    private void verifyRecordedReturnAttempt(final ShipmentId shipmentId) {
        verify(logisticsService).save(argThat((Set<LogisticsRequest> attempts) -> attempts.size() == 1
                && attempts.iterator().next().getShipmentId().equals(shipmentId)
                && attempts.iterator().next().getProcessType() == ProcessType.RETURN
                && attempts.iterator().next().getDeliveryStatus() == DeliveryStatus.RETURN
                && TOKEN.equals(attempts.iterator().next().getReturnToken())));
    }

    private static ShipmentReturnItem item(final String trackingNumber, final ReturnToken returnToken) {
        return new ShipmentReturnItem(new TrackingNumber(trackingNumber), new DepartmentCode("KT1"),
                new SupplierCode("SUP-01"), DeliveryStatus.RETURN, returnToken);
    }

    private static ShipmentReturnDetail detail(final String trackingNumber, final Long shipmentId,
                                               final UpdateStatus updateStatus, final String errorMessage) {
        return new ShipmentReturnDetail(new TrackingNumber(trackingNumber), null, new ShipmentId(shipmentId), null,
                new SupplierCode("SUP-01"), new DepartmentCode("KT1"), DeliveryStatus.RETURN, TOKEN,
                updateStatus, errorMessage);
    }
}
