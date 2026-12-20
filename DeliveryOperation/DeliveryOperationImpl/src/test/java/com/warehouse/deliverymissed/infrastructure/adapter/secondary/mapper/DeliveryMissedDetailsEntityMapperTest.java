package com.warehouse.deliverymissed.infrastructure.adapter.secondary.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.DeliveryMissedDetailsEntity;

class DeliveryMissedDetailsEntityMapperTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final Instant PROPOSED_DATE = Instant.parse("2027-01-10T10:00:00Z");

    private final DeliveryMissedFactory deliveryMissedFactory = new DeliveryMissedFactory(Clock.systemUTC());

    @Test
    void shouldMapDeliveryMissedToEntity() {
        final DeliveryMissed deliveryMissed = deliveryMissed(DeliveryInstruction.NEW_ADDRESS);

        final DeliveryMissedDetailsEntity entity = DeliveryMissedDetailsEntityMapper.toEntity(deliveryMissed);

        assertThat(entity.getDeliveryMissedDetailId().value())
                .isEqualTo(deliveryMissed.deliveryMissedDetailId().value());
        assertThat(entity.getShipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(entity.getDeliveryAttemptNumber()).isEqualTo(2);
        assertThat(entity.getPlannedDeliveryDate()).isEqualTo(deliveryMissed.plannedDeliveryDate());
        assertThat(entity.getNewProposedDate()).isEqualTo(PROPOSED_DATE);
        assertThat(entity.getAddressChanged()).isTrue();
        assertThat(entity.getSuggestedAction()).isEqualTo("REDIRECT_TO_NEW_ADDRESS");
        assertThat(entity.getIncidentReport()).isEqualTo("Call before delivery");
        assertThat(entity.getCreated()).isEqualTo(deliveryMissed.created());
    }

    @ParameterizedTest
    @EnumSource(value = DeliveryInstruction.class, mode = EnumSource.Mode.EXCLUDE, names = "NEW_ADDRESS")
    void shouldMarkAddressAsUnchangedForOtherInstructions(final DeliveryInstruction instruction) {
        final DeliveryMissedDetailsEntity entity =
                DeliveryMissedDetailsEntityMapper.toEntity(deliveryMissed(instruction));

        assertThat(entity.getAddressChanged()).isFalse();
    }

    private DeliveryMissed deliveryMissed(final DeliveryInstruction instruction) {
        return deliveryMissedFactory.create(SHIPMENT_ID, new TrackingNumber("TRK-1"), new DeliveryAttemptNumber(1),
                new DeliveryMissedInstruction(instruction, "Call before delivery", SHIPMENT_ID, PROPOSED_DATE), 3);
    }
}
