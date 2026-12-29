package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.HandoverReceipt;

class DeliveryEntityMapperTest {

    private final DeliveryEntityMapper mapper = new DeliveryEntityMapper();

    @Test
    void shouldRestoreSameDeliveryFromEntity() {
        final Delivery signed = delivery(SHIPMENT, PickupMethod.LOCKER, DeliveryMethod.PICKUP_POINT, true);
        signed.notifyCollected(BY_COURIER, REQUESTED_AT.plusSeconds(1));
        signed.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, REQUESTED_AT.plusSeconds(2));
        signed.notifyDelivered(new SignatureId(3L), new HandoverReceipt(HandoverPlace.values()[0], "Anna", "Note"),
                BY_COURIER, REQUESTED_AT.plusSeconds(3));

        for (final Delivery delivery : List.of(shipmentDelivery(), palletDelivery(), signed, failedDelivery(),
                closedDelivery(), canceledDelivery())) {
            delivery.applyPersistedVersion(4L);

            assertThat(mapper.toDomain(mapper.toEntity(delivery)).state()).isEqualTo(delivery.state());
        }
    }
}
