package com.warehouse.delivery.application.listener;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.delivery.application.port.secondary.CourierServicePort;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.event.DeliveryReadModelRebuilt;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.AssignedCourier;
import com.warehouse.shipment.api.event.snapshot.ShipmentDeliveryReadModelData;
import org.junit.jupiter.api.Test;

class ShipmentDeliveryDetailsTranslatorTest {

    private final CourierServicePort courierServicePort = mock(CourierServicePort.class);
    private final ShipmentDeliveryDetailsTranslator translator =
            new ShipmentDeliveryDetailsTranslator(courierServicePort);

    @Test
    void shouldDescribeShipmentDeliveryWithAssignedCourier() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT);
        delivery.assignCourier(COURIER);
        when(courierServicePort.findCourier(COURIER.supplierId()))
                .thenReturn(Optional.of(new AssignedCourier(new SupplierCode("genfgr"), "Anna Nowak")));

        assertThat(translator.translate(new DeliveryModified(delivery.snapshot(), Instant.now())))
                .extracting(event -> event.payload())
                .containsExactly(new ShipmentDeliveryReadModelData(new ShipmentId(10L), ORIGIN, DESTINATION,
                        DESTINATION, null, null, new SupplierCode("genfgr"), "Anna Nowak"));
    }

    @Test
    void shouldDescribeRebuiltDelivery() {
        assertThat(translator.translate(new DeliveryReadModelRebuilt(closedDelivery().snapshot(), Instant.now())))
                .hasSize(1)
                .allSatisfy(event -> assertThat(event.payload().deliveredAt()).isEqualTo(OCCURRED_AT));
    }

    @Test
    void shouldIgnoreCanceledAndPalletDeliveries() {
        assertThat(translator.translate(new DeliveryCanceled(canceledDelivery().snapshot(), Instant.now()))).isEmpty();
        assertThat(translator.translate(new DeliveryModified(palletDelivery().snapshot(), Instant.now()))).isEmpty();
    }
}
