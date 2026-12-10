package com.warehouse.shipment.infrastructure.adapter.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentApiServiceMapper;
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
        when(this.shipmentPort.acceptShipmentInDepartment(trackingNumber)).thenReturn(shipmentResult(null));

        assertEquals(new ShipmentId(1L), this.adapter.acceptShipmentInDepartment(trackingNumber).shipmentId());
    }

    @Test
    void shouldSendShipmentOutForDelivery() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-OFD-1");
        when(this.shipmentPort.sendShipmentOutForDelivery(trackingNumber)).thenReturn(shipmentResult(null));

        assertEquals(new ShipmentId(1L), this.adapter.sendShipmentOutForDelivery(trackingNumber).shipmentId());
    }

    private ShipmentResult shipmentResult(final ShipmentId relatedShipmentId) {
        final Shipment shipment = ShipmentFixture.builder()
                .shipmentRelatedId(relatedShipmentId)
                .build();
        return new ShipmentResult(shipment.snapshot());
    }
}
