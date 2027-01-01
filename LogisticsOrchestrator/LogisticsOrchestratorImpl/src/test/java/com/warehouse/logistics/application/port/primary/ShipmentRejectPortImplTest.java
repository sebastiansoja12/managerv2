package com.warehouse.logistics.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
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
import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectDetail;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryRejectServicePort;
import com.warehouse.logistics.application.service.LogisticsService;
import com.warehouse.logistics.domain.vo.RejectReason;

class ShipmentRejectPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("6b1c8d2e-3f4a-4b5c-9d6e-8f9a0b1c2d3e"));
    private static final DepartmentCode DEPARTMENT = new DepartmentCode("KT1");
    private static final SupplierCode SUPPLIER = new SupplierCode("SUP-01");
    private static final RejectReason REASON = new RejectReason("Recipient unavailable");

    private final DeliveryRejectServicePort deliveryRejectServicePort = mock(DeliveryRejectServicePort.class);
    private final LogisticsService logisticsService = mock(LogisticsService.class);

    private final ShipmentRejectPortImpl shipmentRejectPort =
            new ShipmentRejectPortImpl(deliveryRejectServicePort, logisticsService);

    @Test
    void shouldRecordDeliveryAttemptsOnlyForSuccessfullyRejectedShipments() {
        final DeliveryRejectRequest command = new DeliveryRejectRequest(PROCESS_ID, null, List.of());
        final DeliveryRejectResponse result = new DeliveryRejectResponse(List.of(
                detail("TRK-1", 1L, 11L, true, null),
                detail("TRK-2", 2L, null, false, "Shipment TRK-2 not found")));
        when(deliveryRejectServicePort.reject(command)).thenReturn(result);

        final DeliveryRejectResponse rejected = shipmentRejectPort.reject(command);

        assertSame(result, rejected);
        assertFalse(rejected.allSucceeded());
        assertEquals("Shipment TRK-2 not found", rejected.failureDescription());
        final LogisticsRequest attempt = LogisticsRequest.builder()
                .shipmentId(new ShipmentId(1L))
                .newShipmentId(new ShipmentId(11L))
                .departmentCode(DEPARTMENT)
                .supplierCode(SUPPLIER)
                .deliveryStatus(DeliveryStatus.REJECTED)
                .rejectReason(REASON)
                .processType(ProcessType.REJECT)
                .build();
        verify(logisticsService).save(argThat((Set<LogisticsRequest> attempts) ->
                attempts.size() == 1 && sameAttempt(attempts.iterator().next(), attempt)));
    }

    private static boolean sameAttempt(final LogisticsRequest actual, final LogisticsRequest expected) {
        return expected.getShipmentId().equals(actual.getShipmentId())
                && expected.getNewShipmentId().equals(actual.getNewShipmentId())
                && expected.getRejectReason().equals(actual.getRejectReason())
                && expected.getProcessType() == actual.getProcessType()
                && expected.getDeliveryStatus() == actual.getDeliveryStatus();
    }

    private static ShipmentRejectDetail detail(final String trackingNumber, final Long shipmentId,
                                               final Long newShipmentId, final boolean success,
                                               final String errorMessage) {
        return new ShipmentRejectDetail(new TrackingNumber(trackingNumber), null, new ShipmentId(shipmentId),
                newShipmentId == null ? null : new ShipmentId(newShipmentId), SUPPLIER, DEPARTMENT,
                DeliveryStatus.REJECTED, REASON, success, errorMessage);
    }
}
