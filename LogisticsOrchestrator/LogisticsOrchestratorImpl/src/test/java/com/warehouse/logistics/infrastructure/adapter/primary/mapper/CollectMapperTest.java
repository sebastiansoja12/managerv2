package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.domain.enumeration.CollectType;
import com.warehouse.logistics.domain.vo.CollectDetail;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.terminal.jaxb.CollectDetailType;
import com.warehouse.terminal.jaxb.CollectDetailsType;
import com.warehouse.terminal.jaxb.CollectRequest;
import com.warehouse.terminal.jaxb.CollectResponse;
import com.warehouse.terminal.jaxb.CollectResponseDetailType;
import com.warehouse.terminal.jaxb.IdentificationMethodType;

class CollectMapperTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("6f0f3a5e-2d0c-4b8e-9a39-2f7d0d3c1a11"));

    private final CollectMapper collectMapper = new CollectMapper();

    @Test
    void shouldMapTrimmedTrackingNumbersFromCollectRequest() {
        final CollectDetailType collectDetail = new CollectDetailType();
        collectDetail.setTrackingNumber(" TRK-001 ");
        collectDetail.setIdentificationMethod(IdentificationMethodType.SCANNED);
        final CollectDetailsType collectDetails = new CollectDetailsType();
        collectDetails.getCollectDetail().add(collectDetail);
        final CollectRequest collectRequest = new CollectRequest();
        collectRequest.setCollectDetails(collectDetails);

        final DeliveryCollectRequest command = collectMapper.map(PROCESS_ID, collectRequest);

        assertAll(
                () -> assertEquals(PROCESS_ID, command.processId()),
                () -> assertEquals(List.of(new CollectDetail(new TrackingNumber("TRK-001"), CollectType.SCANNED)),
                        command.trackingNumbers())
        );
    }

    @Test
    void shouldMarkShipmentWithoutIdentificationMethodAsUnknown() {
        final CollectDetailType collectDetail = new CollectDetailType();
        collectDetail.setTrackingNumber("TRK-001");
        final CollectDetailsType collectDetails = new CollectDetailsType();
        collectDetails.getCollectDetail().add(collectDetail);
        final CollectRequest collectRequest = new CollectRequest();
        collectRequest.setCollectDetails(collectDetails);

        assertEquals(List.of(new CollectDetail(new TrackingNumber("TRK-001"), CollectType.UNKNOWN)),
                collectMapper.map(PROCESS_ID, collectRequest).trackingNumbers());
    }

    @Test
    void shouldReportPartialFailureInCollectResponse() {
        final DeliveryCollectResponse result = new DeliveryCollectResponse(List.of(
                new ShipmentCollectDetail(new TrackingNumber("TRK-001"), new ShipmentId(100L), true, null, null),
                new ShipmentCollectDetail(new TrackingNumber("TRK-002"), null, false, "SCAN_REQUIRED", "Shipment was not found")));

        final CollectResponse collectResponse = collectMapper.map(PROCESS_ID, result);

        final List<CollectResponseDetailType> details = collectResponse.getCollectResponseDetails().getCollectResponseDetail();
        assertAll(
                () -> assertEquals(PROCESS_ID.value().toString(), collectResponse.getProcessId()),
                () -> assertFalse(collectResponse.isSuccess()),
                () -> assertEquals("Shipment was not found", collectResponse.getErrorMessage()),
                () -> assertEquals(2, details.size()),
                () -> assertTrue(details.get(0).isSuccess()),
                () -> assertEquals("TRK-001", details.get(0).getTrackingNumber()),
                () -> assertFalse(details.get(1).isSuccess()),
                () -> assertEquals("TRK-002", details.get(1).getTrackingNumber()),
                () -> assertEquals("Shipment was not found", details.get(1).getErrorMessage()),
                () -> assertEquals("SCAN_REQUIRED", details.get(1).getErrorCode())
        );
    }
}
