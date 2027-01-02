package com.warehouse.shipment.infrastructure.adapter.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentApiServiceMapper;
import com.warehouse.shipment.infrastructure.adapter.secondary.exception.ShipmentNotFoundException;
import com.warehouse.shipment.infrastructure.dto.SourceShipmentDto;

@ExtendWith(MockitoExtension.class)
class ShipmentLogisticsApiServiceAdapterTest {

    @Mock
    private ShipmentPort shipmentPort;

    private ShipmentLogisticsApiServiceAdapter adapter;

    @BeforeEach
    void setUp() {
        this.adapter = new ShipmentLogisticsApiServiceAdapter(this.shipmentPort, new ShipmentApiServiceMapper());
    }

    @Test
    void shouldReturnSourceShipmentOfRelatedShipment() {
        when(this.shipmentPort.findSourceShipment(new ShipmentId(2L)))
                .thenReturn(Optional.of(shipmentResult(new ShipmentId(2L))));

        final Optional<SourceShipmentDto> sourceShipment = this.adapter.findSourceShipment(new ShipmentId(2L));

        assertTrue(sourceShipment.isPresent());
        assertEquals(new ShipmentId(1L), sourceShipment.get().shipmentId());
    }

    @Test
    void shouldReturnEmptyWhenShipmentHasNoSourceShipment() {
        when(this.shipmentPort.findSourceShipment(new ShipmentId(2L))).thenReturn(Optional.empty());

        assertTrue(this.adapter.findSourceShipment(new ShipmentId(2L)).isEmpty());
    }

    @Test
    void shouldAcceptShipmentInDepartment() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-ACC-1");
        when(this.shipmentPort.acceptShipmentInDepartment(trackingNumber, new SupplierId(4L), new VehicleId(7L)))
                .thenReturn(shipmentResult(null));

        assertEquals(new ShipmentId(1L), this.adapter.acceptShipmentInDepartment(trackingNumber, new SupplierId(4L),
                new VehicleId(7L)).shipmentId());
    }

    @Test
    void shouldSendShipmentOutForDelivery() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-OFD-1");
        when(this.shipmentPort.sendShipmentOutForDelivery(trackingNumber)).thenReturn(shipmentResult(null));

        assertEquals(new ShipmentId(1L), this.adapter.sendShipmentOutForDelivery(trackingNumber).shipmentId());
    }

    @Test
    void shouldFindShipmentIdByTrackingNumber() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-COL-1");
        when(this.shipmentPort.findShipmentId(trackingNumber)).thenReturn(new ShipmentId(1L));

        assertEquals(Optional.of(new ShipmentId(1L)), this.adapter.findShipmentId(trackingNumber));
    }

    @Test
    void shouldFindNoShipmentForUnknownTrackingNumber() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-COL-2");
        when(this.shipmentPort.findShipmentId(trackingNumber))
                .thenThrow(new ShipmentNotFoundException("Shipment was not found"));

        assertTrue(this.adapter.findShipmentId(trackingNumber).isEmpty());
    }

    @Test
    void shouldNotHideOtherLookupFailures() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-COL-3");
        when(this.shipmentPort.findShipmentId(trackingNumber)).thenThrow(new IllegalStateException("Database unavailable"));

        assertThrows(IllegalStateException.class, () -> this.adapter.findShipmentId(trackingNumber));
    }

    private ShipmentResult shipmentResult(final ShipmentId relatedShipmentId) {
        final Shipment shipment = ShipmentFixture.builder()
                .shipmentRelatedId(relatedShipmentId)
                .build();
        return new ShipmentResult(shipment.snapshot());
    }
}
