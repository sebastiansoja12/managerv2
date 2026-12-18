package com.warehouse.deliverycollect.infrastructure.adapter.primary.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverycollect.api.dto.CollectDetailDto;
import com.warehouse.deliverycollect.api.dto.CollectTypeDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectRequestDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectResultDto;
import com.warehouse.deliverycollect.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.deliverycollect.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.deliverycollect.domain.enumeration.CollectFailureReason;
import com.warehouse.deliverycollect.domain.enumeration.CollectType;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;
import com.warehouse.deliverycollect.domain.vo.CollectResult;

class DeliveryCollectApiMapperTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("6f0f3a5e-2d0c-4b8e-9a39-2f7d0d3c1a11"));

    private static final TrackingNumber SCANNED = new TrackingNumber("TRK-001");

    private static final TrackingNumber MANUAL = new TrackingNumber("TRK-002");

    private static final TrackingNumber UNKNOWN = new TrackingNumber("TRK-003");

    private final DeliveryCollectApiMapper deliveryCollectApiMapper = new DeliveryCollectApiMapper();

    @Test
    void shouldKeepCollectTypeOfEveryShipment() {
        final DeliveryCollectRequestDto deliveryCollectRequest = new DeliveryCollectRequestDto(PROCESS_ID, List.of(
                new CollectDetailDto(SCANNED, CollectTypeDto.SCANNED),
                new CollectDetailDto(MANUAL, CollectTypeDto.MANUAL),
                new CollectDetailDto(UNKNOWN, CollectTypeDto.UNKNOWN)));

        assertEquals(new DeliveryCollectRequest(PROCESS_ID, List.of(
                        new CollectDetail(SCANNED, CollectType.SCANNED),
                        new CollectDetail(MANUAL, CollectType.MANUAL),
                        new CollectDetail(UNKNOWN, CollectType.UNKNOWN))),
                deliveryCollectApiMapper.map(deliveryCollectRequest));
    }

    @Test
    void shouldReturnErrorCodeOfRejectedShipment() {
        final DeliveryCollectResponse response = new DeliveryCollectResponse(List.of(
                CollectResult.rejected(MANUAL, CollectFailureReason.SCAN_REQUIRED)));

        assertEquals(List.of(new DeliveryCollectResultDto(MANUAL, null, false, "SCAN_REQUIRED",
                "Shipment must be scanned at pickup")), deliveryCollectApiMapper.map(response).results());
    }
}
