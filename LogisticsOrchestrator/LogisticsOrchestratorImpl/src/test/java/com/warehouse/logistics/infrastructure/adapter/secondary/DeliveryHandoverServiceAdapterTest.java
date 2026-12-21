package com.warehouse.logistics.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.api.DeliveryHandoverApiService;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverRequestDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResponseDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResultDto;
import com.warehouse.deliveryhandover.api.dto.HandoverTypeDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.domain.enumeration.HandoverType;
import com.warehouse.logistics.domain.vo.HandoverCode;
import com.warehouse.logistics.domain.vo.HandoverShipment;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryHandoverDtoMapper;

class DeliveryHandoverServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("7e2b4c6d-1a3f-4b5c-9d8e-0f1a2b3c4d5e"));
    private static final TrackingNumber WITH_CODE = new TrackingNumber("TRK-001");
    private static final TrackingNumber WITHOUT_CODE = new TrackingNumber("TRK-002");

    private final DeliveryHandoverApiService deliveryHandoverApiService = mock(DeliveryHandoverApiService.class);

    private final DeliveryHandoverServiceAdapter adapter = new DeliveryHandoverServiceAdapter(
            deliveryHandoverApiService, new DeliveryHandoverDtoMapper());

    @Test
    void shouldMapCommandToRequestWithCodesAndOfflineFlag() {
        final ShipmentHandoverRequest command = new ShipmentHandoverRequest(PROCESS_ID,
                List.of(new HandoverShipment(WITH_CODE, new HandoverCode("123456"), HandoverType.SCANNED),
                        new HandoverShipment(WITHOUT_CODE, null, HandoverType.MANUAL)),
                "Jan Kowalski", "signature", true, HandoverPlace.SAFE_PLACE, "za furtką");
        when(deliveryHandoverApiService.handOver(any(DeliveryHandoverRequestDto.class)))
                .thenReturn(new DeliveryHandoverResponseDto(List.of(), false));

        adapter.handOver(command);

        final ArgumentCaptor<DeliveryHandoverRequestDto> request = ArgumentCaptor.forClass(DeliveryHandoverRequestDto.class);
        verify(deliveryHandoverApiService).handOver(request.capture());
        assertEquals(PROCESS_ID, request.getValue().processId());
        assertEquals(2, request.getValue().shipments().size());
        assertEquals(WITH_CODE, request.getValue().shipments().get(0).trackingNumber());
        assertEquals("123456", request.getValue().shipments().get(0).handoverCode());
        assertEquals(WITHOUT_CODE, request.getValue().shipments().get(1).trackingNumber());
        assertNull(request.getValue().shipments().get(1).handoverCode());
        assertEquals(HandoverTypeDto.SCANNED, request.getValue().shipments().get(0).handoverType());
        assertEquals(HandoverTypeDto.MANUAL, request.getValue().shipments().get(1).handoverType());
        assertEquals("Jan Kowalski", request.getValue().recipientName());
        assertEquals("signature", request.getValue().signature());
        assertTrue(request.getValue().registeredOffline());
        assertEquals(HandoverPlace.SAFE_PLACE, request.getValue().handoverPlace());
        assertEquals("za furtką", request.getValue().handoverNote());
    }

    @Test
    void shouldMapResponseBackToResult() {
        when(deliveryHandoverApiService.handOver(any(DeliveryHandoverRequestDto.class)))
                .thenReturn(new DeliveryHandoverResponseDto(List.of(
                        new DeliveryHandoverResultDto(WITH_CODE, new ShipmentId(100L), true, null, null),
                        new DeliveryHandoverResultDto(WITHOUT_CODE, null, false, "CODE_INVALID", "Handover code is wrong")), true));

        final ShipmentHandoverResponse result = adapter.handOver(new ShipmentHandoverRequest(PROCESS_ID,
                List.of(new HandoverShipment(WITH_CODE, null, HandoverType.UNKNOWN),
                        new HandoverShipment(WITHOUT_CODE, null, HandoverType.UNKNOWN)),
                null, null, false, null, null));

        assertTrue(result.recipientSigned());
        assertEquals(List.of(
                new ShipmentHandoverDetail(WITH_CODE, new ShipmentId(100L), true, null, null),
                new ShipmentHandoverDetail(WITHOUT_CODE, null, false, "CODE_INVALID", "Handover code is wrong")), result.details());
        assertFalse(result.allHandedOver());
    }
}
