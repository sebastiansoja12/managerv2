package com.warehouse.deliverycollect;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverycollect.application.port.primary.DeliveryCollectPortImpl;
import com.warehouse.deliverycollect.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.deliverycollect.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.deliverycollect.application.port.secondary.ProcessHubServicePort;
import com.warehouse.deliverycollect.application.port.secondary.ShipmentCollectServicePort;
import com.warehouse.deliverycollect.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliverycollect.domain.enumeration.CollectFailureReason;
import com.warehouse.deliverycollect.domain.enumeration.CollectType;
import com.warehouse.deliverycollect.domain.exception.EmptyDeliveryCollectException;
import com.warehouse.deliverycollect.domain.validator.PickupScanValidator;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;
import com.warehouse.deliverycollect.domain.vo.CollectResult;
import com.warehouse.deliverycollect.domain.vo.PickupRequirements;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class DeliveryCollectPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("6f0f3a5e-2d0c-4b8e-9a39-2f7d0d3c1a11"));

    @Mock
    private ShipmentCollectServicePort shipmentCollectServicePort;

    @Mock
    private SupplierConfigurationServicePort supplierConfigurationServicePort;

    @Mock
    private ProcessHubServicePort processHubServicePort;

    private DeliveryCollectPortImpl deliveryCollectPort;

    @BeforeEach
    void setUp() {
        lenient().when(supplierConfigurationServicePort.findPickupRequirements(PROCESS_ID))
                .thenReturn(new PickupRequirements(false, false));
        deliveryCollectPort = new DeliveryCollectPortImpl(shipmentCollectServicePort, supplierConfigurationServicePort,
                processHubServicePort, new PickupScanValidator());
    }

    @Test
    void shouldReturnResultForEveryTrackingNumberWhenOneShipmentCannotBeCollected() {
        final TrackingNumber collectedTrackingNumber = new TrackingNumber("TRK-001");
        final TrackingNumber rejectedTrackingNumber = new TrackingNumber("TRK-002");
        when(shipmentCollectServicePort.collect(PROCESS_ID, collectedTrackingNumber))
                .thenReturn(CollectResult.collected(collectedTrackingNumber, new ShipmentId(100L)));
        when(shipmentCollectServicePort.collect(PROCESS_ID, rejectedTrackingNumber))
                .thenReturn(CollectResult.failed(rejectedTrackingNumber, "Shipment was not found"));

        final DeliveryCollectResponse response = deliveryCollectPort.collect(new DeliveryCollectRequest(PROCESS_ID,
                List.of(new CollectDetail(collectedTrackingNumber, CollectType.SCANNED),
                        new CollectDetail(rejectedTrackingNumber, CollectType.MANUAL))));

        assertAll(
                () -> assertEquals(2, response.results().size()),
                () -> assertTrue(response.results().get(0).collected()),
                () -> assertEquals(new ShipmentId(100L), response.results().get(0).shipmentId()),
                () -> assertFalse(response.results().get(1).collected()),
                () -> assertEquals("Shipment was not found", response.results().get(1).errorMessage())
        );
    }

    @Test
    void shouldCollectDuplicatedTrackingNumberOnlyOnce() {
        final TrackingNumber trackingNumber = new TrackingNumber("TRK-001");
        when(shipmentCollectServicePort.collect(PROCESS_ID, trackingNumber))
                .thenReturn(CollectResult.collected(trackingNumber, new ShipmentId(100L)));

        final DeliveryCollectResponse response = deliveryCollectPort.collect(new DeliveryCollectRequest(PROCESS_ID,
                List.of(new CollectDetail(trackingNumber, CollectType.SCANNED),
                        new CollectDetail(trackingNumber, CollectType.SCANNED))));

        assertEquals(List.of(CollectResult.collected(trackingNumber, new ShipmentId(100L))), response.results());
        verify(shipmentCollectServicePort, times(1)).collect(PROCESS_ID, trackingNumber);
    }

    @Test
    void shouldThrowExceptionWhenRequestDoesNotContainTrackingNumbers() {
        final DeliveryCollectRequest deliveryCollectRequest = new DeliveryCollectRequest(PROCESS_ID, List.of());

        assertThrows(EmptyDeliveryCollectException.class, () -> deliveryCollectPort.collect(deliveryCollectRequest));
    }

    @Test
    void shouldRejectOnlyManualShipmentWhenInvalidShipmentsAreSkipped() {
        final CollectDetail scanned = new CollectDetail(new TrackingNumber("TRK-001"), CollectType.SCANNED);
        final CollectDetail manual = new CollectDetail(new TrackingNumber("TRK-002"), CollectType.MANUAL);
        when(supplierConfigurationServicePort.findPickupRequirements(PROCESS_ID))
                .thenReturn(new PickupRequirements(true, true));
        when(shipmentCollectServicePort.collect(PROCESS_ID, scanned.trackingNumber()))
                .thenReturn(CollectResult.collected(scanned.trackingNumber(), new ShipmentId(100L)));

        final DeliveryCollectResponse response = deliveryCollectPort.collect(
                new DeliveryCollectRequest(PROCESS_ID, List.of(scanned, manual)));

        assertEquals(List.of(CollectResult.collected(scanned.trackingNumber(), new ShipmentId(100L)),
                CollectResult.rejected(manual.trackingNumber(), CollectFailureReason.SCAN_REQUIRED)), response.results());
        verify(shipmentCollectServicePort, never()).collect(PROCESS_ID, manual.trackingNumber());
        verify(processHubServicePort).registerCollectRejection(PROCESS_ID, manual, CollectFailureReason.SCAN_REQUIRED);
        verifyNoMoreInteractions(processHubServicePort);
    }

    @Test
    void shouldRejectWholeRequestWhenInvalidShipmentsAreNotSkipped() {
        final CollectDetail scanned = new CollectDetail(new TrackingNumber("TRK-001"), CollectType.SCANNED);
        final CollectDetail manual = new CollectDetail(new TrackingNumber("TRK-002"), CollectType.MANUAL);
        when(supplierConfigurationServicePort.findPickupRequirements(PROCESS_ID))
                .thenReturn(new PickupRequirements(true, false));

        final DeliveryCollectResponse response = deliveryCollectPort.collect(
                new DeliveryCollectRequest(PROCESS_ID, List.of(scanned, manual)));

        assertEquals(List.of(
                CollectResult.rejected(scanned.trackingNumber(), CollectFailureReason.REQUEST_REJECTED),
                CollectResult.rejected(manual.trackingNumber(), CollectFailureReason.SCAN_REQUIRED)), response.results());
        verifyNoInteractions(shipmentCollectServicePort);
        verify(processHubServicePort).registerCollectRejection(PROCESS_ID, scanned, CollectFailureReason.REQUEST_REJECTED);
        verify(processHubServicePort).registerCollectRejection(PROCESS_ID, manual, CollectFailureReason.SCAN_REQUIRED);
    }

    @Test
    void shouldCollectShipmentFromTerminalThatSendsNoIdentificationMethodWhenScanIsRequired(
            final CapturedOutput output) {
        final CollectDetail unknown = new CollectDetail(new TrackingNumber("TRK-001"), CollectType.UNKNOWN);
        when(supplierConfigurationServicePort.findPickupRequirements(PROCESS_ID))
                .thenReturn(new PickupRequirements(true, false));
        when(shipmentCollectServicePort.collect(PROCESS_ID, unknown.trackingNumber()))
                .thenReturn(CollectResult.collected(unknown.trackingNumber(), new ShipmentId(100L)));

        final DeliveryCollectResponse response = deliveryCollectPort.collect(
                new DeliveryCollectRequest(PROCESS_ID, List.of(unknown)));

        assertTrue(response.results().get(0).collected());
        verifyNoInteractions(processHubServicePort);
        assertTrue(output.getAll().contains("shipment TRK-001 has no identification method"));
    }

    @Test
    void shouldCollectShipmentAddedManuallyAndThenScannedInTheSameRequest() {
        final TrackingNumber trackingNumber = new TrackingNumber("TRK-001");
        final CollectResult collected = CollectResult.collected(trackingNumber, new ShipmentId(100L));
        when(supplierConfigurationServicePort.findPickupRequirements(PROCESS_ID))
                .thenReturn(new PickupRequirements(true, false));
        when(shipmentCollectServicePort.collect(PROCESS_ID, trackingNumber)).thenReturn(collected);

        final DeliveryCollectResponse response = deliveryCollectPort.collect(new DeliveryCollectRequest(PROCESS_ID,
                List.of(new CollectDetail(trackingNumber, CollectType.MANUAL),
                        new CollectDetail(trackingNumber, CollectType.SCANNED))));

        assertEquals(List.of(collected), response.results());
    }

    @Test
    void shouldCollectManualShipmentWhenScanIsNotRequired() {
        final CollectDetail manual = new CollectDetail(new TrackingNumber("TRK-001"), CollectType.MANUAL);
        when(shipmentCollectServicePort.collect(PROCESS_ID, manual.trackingNumber()))
                .thenReturn(CollectResult.collected(manual.trackingNumber(), new ShipmentId(100L)));

        final DeliveryCollectResponse response = deliveryCollectPort.collect(
                new DeliveryCollectRequest(PROCESS_ID, List.of(manual)));

        assertTrue(response.results().get(0).collected());
        verifyNoInteractions(processHubServicePort);
    }
}
