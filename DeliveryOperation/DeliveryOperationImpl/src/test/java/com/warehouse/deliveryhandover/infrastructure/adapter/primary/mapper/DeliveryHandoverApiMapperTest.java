package com.warehouse.deliveryhandover.infrastructure.adapter.primary.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverRequestDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverShipmentDto;
import com.warehouse.deliveryhandover.application.port.primary.command.DeliveryHandoverRequest;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;

class DeliveryHandoverApiMapperTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("0b9a1f2e-6c4d-4a7e-8f11-3d2c1b0a9e87"));

    private final DeliveryHandoverApiMapper mapper = new DeliveryHandoverApiMapper();

    @Test
    void shouldMapShipmentsWithAndWithoutCode() {
        final TrackingNumber withCode = new TrackingNumber("TRK-001");
        final TrackingNumber withoutCode = new TrackingNumber("TRK-002");

        final DeliveryHandoverRequest command = mapper.map(new DeliveryHandoverRequestDto(PROCESS_ID,
                List.of(new DeliveryHandoverShipmentDto(withCode, "123456"),
                        new DeliveryHandoverShipmentDto(withoutCode, null)),
                "Jan Kowalski", "signature", false));

        assertEquals(List.of(new HandoverShipment(withCode, new HandoverCode("123456")),
                new HandoverShipment(withoutCode, null)), command.shipments());
        assertFalse(command.registeredOffline());
    }

    @Test
    void shouldCarryRegisteredOfflineFlag() {
        final DeliveryHandoverRequest command = mapper.map(
                new DeliveryHandoverRequestDto(PROCESS_ID, List.of(), null, null, true));

        assertTrue(command.registeredOffline());
    }

    @Test
    void shouldKeepNullShipmentsForEmptyHandoverRejection() {
        final DeliveryHandoverRequest command = mapper.map(
                new DeliveryHandoverRequestDto(PROCESS_ID, null, null, null, false));

        assertNull(command.shipments());
    }

    @Test
    void shouldMapEmptyShipmentsToEmptyShipments() {
        final DeliveryHandoverRequest command = mapper.map(
                new DeliveryHandoverRequestDto(PROCESS_ID, List.of(), null, null, false));

        assertEquals(List.of(), command.shipments());
    }

    @Test
    void shouldNotExposeHandoverCodeInShipmentDtoToString() {
        final String text = new DeliveryHandoverShipmentDto(new TrackingNumber("TRK-001"), "123456").toString();

        assertFalse(text.contains("123456"));
    }
}
