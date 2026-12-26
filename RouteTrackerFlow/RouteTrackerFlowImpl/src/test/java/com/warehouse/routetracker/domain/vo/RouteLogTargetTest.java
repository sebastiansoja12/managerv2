package com.warehouse.routetracker.domain.vo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.warehouse.routetracker.domain.enumeration.RouteLogTargetType;
import com.warehouse.routetracker.domain.vo.identifier.PalletId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

class RouteLogTargetTest {

    @Test
    void shouldPointToShipment() {
        assertThat(RouteLogTarget.shipment(new ShipmentId(345678L)))
                .isEqualTo(new RouteLogTarget(RouteLogTargetType.SHIPMENT, "345678"));
    }

    @Test
    void shouldPointToPallet() {
        assertThat(RouteLogTarget.pallet(new PalletId("p1")))
                .isEqualTo(new RouteLogTarget(RouteLogTargetType.PALLET, "p1"));
    }

    @Test
    void shouldRejectTargetWithoutTypeOrId() {
        assertThatThrownBy(() -> new RouteLogTarget(null, "1")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new RouteLogTarget(RouteLogTargetType.PALLET, " "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
