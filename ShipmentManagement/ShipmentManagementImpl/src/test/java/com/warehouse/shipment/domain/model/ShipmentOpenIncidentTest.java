package com.warehouse.shipment.domain.model;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.shipment.domain.exception.ShipmentModificationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShipmentOpenIncidentTest {

    @Test
    void shouldRejectManualStatusChangeWhileIncidentIsOpen() {
        final Shipment shipment = ShipmentFixture.paymentNotRequired(ShipmentStatus.ACCEPTED);

        shipment.notifyIncidentOpened();

        assertThat(shipment.isIncidentOpen()).isTrue();
        assertThatThrownBy(shipment::ensureStatusCanBeChangedManually)
                .isInstanceOf(ShipmentModificationException.class);
    }

    @Test
    void shouldAllowManualStatusChangeAfterIncidentIsClosed() {
        final Shipment shipment = ShipmentFixture.builder().incidentOpen(true).build();

        shipment.notifyIncidentClosed();

        assertThat(shipment.isIncidentOpen()).isFalse();
        assertThatCode(shipment::ensureStatusCanBeChangedManually).doesNotThrowAnyException();
    }

    @Test
    void shouldAllowManualStatusChangeWithoutIncident() {
        final Shipment shipment = ShipmentFixture.paymentNotRequired(ShipmentStatus.ACCEPTED);

        assertThatCode(shipment::ensureStatusCanBeChangedManually).doesNotThrowAnyException();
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
