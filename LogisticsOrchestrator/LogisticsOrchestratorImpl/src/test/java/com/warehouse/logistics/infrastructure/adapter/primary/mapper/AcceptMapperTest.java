package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResult;
import com.warehouse.logistics.domain.enumeration.AcceptFailureReason;
import com.warehouse.terminal.jaxb.AcceptDetailType;
import com.warehouse.terminal.jaxb.AcceptDetailsType;
import com.warehouse.terminal.jaxb.AcceptRequest;
import com.warehouse.terminal.jaxb.AcceptResponse;
import com.warehouse.terminal.jaxb.AcceptResponseDetailType;

class AcceptMapperTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("6f0f3a5e-2d0c-4b8e-9a39-2f7d0d3c1a11"));

    private final AcceptMapper acceptMapper = new AcceptMapper();

    @Test
    void shouldMapTrimmedCourierCodeAndTrackingNumbers() {
        final ShipmentAcceptCommand command = acceptMapper.map(PROCESS_ID, request(" SUP-01 "));

        assertEquals(new ShipmentAcceptCommand(PROCESS_ID, new SupplierCode("SUP-01"),
                List.of(new TrackingNumber("TRK-001"))), command);
    }

    @Test
    void shouldMapRequestWithoutCourierCode() {
        assertNull(acceptMapper.map(PROCESS_ID, request(null)).supplierCode());
    }

    @Test
    void shouldReturnErrorCodeOfRefusedIntake() {
        final AcceptResponse response = acceptMapper.map(PROCESS_ID, new ShipmentAcceptResult(List.of(
                ShipmentAcceptDetail.rejected(new TrackingNumber("TRK-001"), AcceptFailureReason.COURIER_NOT_FOUND))));

        assertFalse(response.isSuccess());
        final AcceptResponseDetailType detail = response.getAcceptResponseDetails()
                .getAcceptResponseDetail()
                .getFirst();
        assertEquals("COURIER_NOT_FOUND", detail.getErrorCode());
        assertEquals(AcceptFailureReason.COURIER_NOT_FOUND.message(), detail.getErrorMessage());
    }

    private static AcceptRequest request(final String supplierCode) {
        final AcceptDetailType detail = new AcceptDetailType();
        detail.setTrackingNumber(" TRK-001 ");
        final AcceptDetailsType details = new AcceptDetailsType();
        details.setSupplierCode(supplierCode);
        details.getAcceptDetail().add(detail);
        final AcceptRequest request = new AcceptRequest();
        request.setAcceptDetails(details);
        return request;
    }
}
