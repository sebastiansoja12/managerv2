package com.warehouse.deliveryreturn.domain.vo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;

class IdentifiedShipmentTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(77L);
    private static final ShipmentId SOURCE_SHIPMENT_ID = new ShipmentId(1L);

    @Test
    void shouldPointDraftToItsSourceShipment() {
        List.of(ShipmentStatus.PLANNED, ShipmentStatus.CREATED, ShipmentStatus.PREPARED).forEach(status -> {
            final IdentifiedShipment shipment = new IdentifiedShipment(SHIPMENT_ID, status, SOURCE_SHIPMENT_ID);

            assertThat(shipment.returnIdentity()).contains(new ReturnShipmentIdentity(SOURCE_SHIPMENT_ID, SHIPMENT_ID));
            assertThat(shipment.originalShipmentId()).isEqualTo(SOURCE_SHIPMENT_ID);
        });
    }

    @Test
    void shouldNotTreatCollectedShipmentAsReturnDraft() {
        final IdentifiedShipment shipment =
                new IdentifiedShipment(SHIPMENT_ID, ShipmentStatus.COLLECTED, SOURCE_SHIPMENT_ID);

        assertThat(shipment.returnIdentity()).isEmpty();
        assertThat(shipment.originalShipmentId()).isEqualTo(SHIPMENT_ID);
    }

    @Test
    void shouldNotTreatShipmentWithoutSourceAsReturnDraft() {
        final IdentifiedShipment shipment = new IdentifiedShipment(SHIPMENT_ID, ShipmentStatus.PLANNED, null);

        assertThat(shipment.returnIdentity()).isEmpty();
        assertThat(shipment.originalShipmentId()).isEqualTo(SHIPMENT_ID);
    }
}
