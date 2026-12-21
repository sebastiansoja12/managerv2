package com.warehouse.deliveryhandover.infrastructure.adapter.primary.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverRequestDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResponseDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResultDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverShipmentDto;
import com.warehouse.deliveryhandover.api.dto.HandoverTypeDto;
import com.warehouse.deliveryhandover.application.port.primary.command.DeliveryHandoverRequest;
import com.warehouse.deliveryhandover.application.port.primary.result.DeliveryHandoverResponse;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverType;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.deliveryhandover.domain.vo.HandoverResponse;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;

class DeliveryHandoverApiMapperTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("0b9a1f2e-6c4d-4a7e-8f11-3d2c1b0a9e87"));

    private final DeliveryHandoverApiMapper mapper = new DeliveryHandoverApiMapper();

    @Test
    void shouldMapShipmentsWithAndWithoutCode() {
        final TrackingNumber withCode = new TrackingNumber("TRK-001");
        final TrackingNumber withoutCode = new TrackingNumber("TRK-002");
        final TrackingNumber withoutType = new TrackingNumber("TRK-003");

        final DeliveryHandoverRequest command = mapper.map(new DeliveryHandoverRequestDto(PROCESS_ID,
                List.of(new DeliveryHandoverShipmentDto(withCode, "123456", HandoverTypeDto.SCANNED),
                        new DeliveryHandoverShipmentDto(withoutCode, null, HandoverTypeDto.MANUAL),
                        new DeliveryHandoverShipmentDto(withoutType, null, HandoverTypeDto.UNKNOWN)),
                "Jan Kowalski", "signature", false, HandoverPlace.NEIGHBOUR, "nr 5"));

        assertEquals(List.of(new HandoverShipment(withCode, new HandoverCode("123456"), HandoverType.SCANNED),
                new HandoverShipment(withoutCode, null, HandoverType.MANUAL),
                new HandoverShipment(withoutType, null, HandoverType.UNKNOWN)), command.shipments());
        assertFalse(command.registeredOffline());
        assertEquals(HandoverPlace.NEIGHBOUR, command.handoverPlace());
        assertEquals("nr 5", command.handoverNote());
    }

    @Test
    void shouldCarryErrorCodeOfRefusedShipment() {
        final TrackingNumber trackingNumber = new TrackingNumber("TRK-001");

        final DeliveryHandoverResponseDto response = mapper.map(new DeliveryHandoverResponse(
                List.of(HandoverResponse.failed(trackingNumber, HandoverFailureReason.SCAN_REQUIRED)), false));

        assertEquals(List.of(new DeliveryHandoverResultDto(trackingNumber, null, false, "SCAN_REQUIRED",
                "Shipment must be scanned at delivery")), response.results());
    }

    @Test
    void shouldCarryRegisteredOfflineFlag() {
        final DeliveryHandoverRequest command = mapper.map(
                new DeliveryHandoverRequestDto(PROCESS_ID, List.of(), null, null, true, null, null));

        assertTrue(command.registeredOffline());
    }

    @Test
    void shouldKeepNullShipmentsForEmptyHandoverRejection() {
        final DeliveryHandoverRequest command = mapper.map(
                new DeliveryHandoverRequestDto(PROCESS_ID, null, null, null, false, null, null));

        assertNull(command.shipments());
    }

    @Test
    void shouldMapEmptyShipmentsToEmptyShipments() {
        final DeliveryHandoverRequest command = mapper.map(
                new DeliveryHandoverRequestDto(PROCESS_ID, List.of(), null, null, false, null, null));

        assertEquals(List.of(), command.shipments());
    }

    @Test
    void shouldNotExposeHandoverCodeInShipmentDtoToString() {
        final String text = new DeliveryHandoverShipmentDto(new TrackingNumber("TRK-001"), "123456",
                HandoverTypeDto.SCANNED).toString();

        assertFalse(text.contains("123456"));
    }
}
