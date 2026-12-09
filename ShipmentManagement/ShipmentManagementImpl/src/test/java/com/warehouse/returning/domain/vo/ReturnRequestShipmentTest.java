package com.warehouse.returning.domain.vo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

class ReturnRequestShipmentTest {

    @Test
    void shouldMatchEmailIgnoringCaseAndSpaces() {
        final ReturnRequestShipment shipment = shipment(ShipmentStatus.DELIVERY, "jan@x.pl");

        assertThat(shipment.isRecipientEmail(" Jan@X.pl ")).isTrue();
        assertThat(shipment.isRecipientEmail("other@x.pl")).isFalse();
        assertThat(shipment.isRecipientEmail(null)).isFalse();
        assertThat(shipment.isRecipientEmail("  ")).isFalse();
    }

    @Test
    void shouldNotMatchAnyEmailWhenRecipientHasNoEmail() {
        assertThat(shipment(ShipmentStatus.DELIVERY, null).isRecipientEmail("jan@x.pl")).isFalse();
    }

    @Test
    void shouldBeReturnableOnlyWhenDeliveredOrUndeliverable() {
        assertThat(shipment(ShipmentStatus.DELIVERY, "jan@x.pl").isReturnable()).isTrue();
        assertThat(shipment(ShipmentStatus.UNDELIVERABLE, "jan@x.pl").isReturnable()).isTrue();
        assertThat(shipment(ShipmentStatus.SENT, "jan@x.pl").isReturnable()).isFalse();
    }

    @Test
    void shouldBeReturnableByRecipientOnlyWhenReturnableAndEmailMatches() {
        assertThat(shipment(ShipmentStatus.DELIVERY, "jan@x.pl").canBeReturnedBy(" JAN@x.pl ")).isTrue();
        assertThat(shipment(ShipmentStatus.DELIVERY, "jan@x.pl").canBeReturnedBy("other@x.pl")).isFalse();
        assertThat(shipment(ShipmentStatus.SENT, "jan@x.pl").canBeReturnedBy("jan@x.pl")).isFalse();
    }

    private static ReturnRequestShipment shipment(final ShipmentStatus status, final String email) {
        return new ReturnRequestShipment(new ShipmentId(5L), new TrackingNumber("MGR-RET-1"), status, email,
                "Jan", "PL", new DepartmentId(3L));
    }
}
