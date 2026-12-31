package com.warehouse.shipment.domain.model;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShipmentOpenIncidentTest {

    @Test
    void shouldOpenAndCloseIncident() {
        final Shipment shipment = ShipmentFixture.paymentNotRequired(ShipmentStatus.ACCEPTED);

        shipment.notifyIncidentOpened();
        assertThat(shipment.isIncidentOpen()).isTrue();

        shipment.notifyIncidentClosed();
        assertThat(shipment.isIncidentOpen()).isFalse();
    }

    @Test
    void shouldKeepUpdateTimeWhenIncidentIsOpenedAgain() {
        final Shipment shipment = ShipmentFixture.builder().incidentOpen(true).build();
        final var updatedAt = shipment.getUpdatedAt();

        shipment.notifyIncidentOpened();

        assertThat(shipment.isIncidentOpen()).isTrue();
        assertThat(shipment.getUpdatedAt()).isEqualTo(updatedAt);
    }
}
