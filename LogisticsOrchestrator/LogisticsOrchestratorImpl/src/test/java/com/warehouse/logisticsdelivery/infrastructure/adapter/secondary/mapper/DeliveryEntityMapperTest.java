package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryCommentCode;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryStepOutcome;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.model.DeliveryStep;
import com.warehouse.logisticsdelivery.domain.vo.HandoverReceipt;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity.DeliveryStepEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static com.warehouse.logisticsdelivery.DeliveryFixture.DESTINATION_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.USER_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.localCourierShipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;

class DeliveryEntityMapperTest {

    private final DeliveryEntityMapper mapper = Mappers.getMapper(DeliveryEntityMapper.class);

    @Test
    void shouldMapCommentCodeBetweenDomainAndEntity() {
        final DeliveryStep step = DeliveryStep.attempt(DeliveryId.generate(), DeliveryStatus.DEPOT, null, null, null,
                null, DeliveryCommentCode.REPLACED_BY_PALLET_DELIVERY, 1);

        final DeliveryStepEntity entity = mapper.toEntity(step);
        final DeliveryStep restored = mapper.toDomain(entity);

        assertThat(entity.getCommentCode()).isEqualTo(DeliveryCommentCode.REPLACED_BY_PALLET_DELIVERY);
        assertThat(restored.commentCode()).isEqualTo(DeliveryCommentCode.REPLACED_BY_PALLET_DELIVERY);
        assertThat(restored.comment()).isNull();
    }

    @Test
    void shouldStoreWhoReceivedShipmentAndCourierNote() {
        final HandoverReceipt receipt = new HandoverReceipt(HandoverPlace.NEIGHBOUR, "Ewa Sąsiadka", "nr 5");
        final DeliveryStep step = DeliveryStep.complete(DeliveryId.generate(), null, null, null, receipt, 1);

        final DeliveryStepEntity entity = mapper.toEntity(step);
        final DeliveryStep restored = mapper.toDomain(entity);

        assertThat(entity.getHandoverPlace()).isEqualTo(HandoverPlace.NEIGHBOUR);
        assertThat(entity.getHandoverReceivedBy()).isEqualTo("Ewa Sąsiadka");
        assertThat(entity.getHandoverNote()).isEqualTo("nr 5");
        assertThat(restored.handoverReceipt()).isEqualTo(receipt);
    }

    @Test
    void shouldRestoreStepWithoutHandoverReceipt() {
        final DeliveryStep step = DeliveryStep.complete(DeliveryId.generate(), null, null, null, null, 1);

        assertThat(mapper.toDomain(mapper.toEntity(step)).handoverReceipt()).isNull();
    }

    @Test
    void shouldKeepLegacyTextCommentWithoutCode() {
        final DeliveryStepEntity entity = DeliveryStepEntity.builder()
                .id(DeliveryStepId.generate())
                .deliveryId(DeliveryId.generate())
                .stepNumber(2)
                .attemptedAt(LocalDateTime.now())
                .outcome(DeliveryStepOutcome.IN_PROGRESS)
                .comment("Left at reception")
                .build();

        final DeliveryStep step = mapper.toDomain(entity);

        assertThat(step.comment()).isEqualTo("Left at reception");
        assertThat(step.commentCode()).isNull();
    }

    @Test
    void shouldKeepCollectionThroughEntity() {
        final Delivery delivery = localCourierShipmentDelivery(new ShipmentId(10L));
        delivery.collectBy(new SupplierId(4L), new VehicleId(9L));
        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        final Delivery restored = mapper.toDomain(mapper.toEntity(delivery));

        assertThat(restored.getCollectedBy().releasedAt()).isNotNull();
        assertThat(restored.getCollectedBy()).isEqualTo(delivery.getCollectedBy());
    }

    @Test
    void shouldRestoreDeliveryWithoutCollection() {
        final Delivery delivery = localCourierShipmentDelivery(new ShipmentId(10L));

        assertThat(mapper.toDomain(mapper.toEntity(delivery)).getCollectedBy()).isNull();
    }
}
