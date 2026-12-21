package com.warehouse.shipment.domain.model;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class ShipmentFoundAfterIncidentTest {

    @Test
    void shouldAcceptLostShipmentInDepartmentWhenFound() {
        final Shipment shipment = ShipmentFixture.paymentNotRequired(ShipmentStatus.LOST);

        shipment.acceptAfterFound();

        assertThat(shipment.getShipmentStatus()).isEqualTo(ShipmentStatus.ACCEPTED);
        assertThat(shipment.getAcceptedAt()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(value = ShipmentStatus.class, names = "LOST", mode = EnumSource.Mode.EXCLUDE)
    void shouldKeepStatusOfShipmentThatWasNotLost(final ShipmentStatus shipmentStatus) {
        final Shipment shipment = ShipmentFixture.paymentNotRequired(shipmentStatus);

        shipment.acceptAfterFound();

        assertThat(shipment.getShipmentStatus()).isEqualTo(shipmentStatus);
    }
}
