package com.warehouse.deliverymissed.infrastructure.adapter.secondary.mapper;

import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.DeliveryMissedDetailsEntity;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.id.DeliveryMissedDetailId;

public final class DeliveryMissedDetailsEntityMapper {

    private DeliveryMissedDetailsEntityMapper() {
    }

    public static DeliveryMissedDetailsEntity toEntity(final DeliveryMissed deliveryMissed) {
        return DeliveryMissedDetailsEntity.builder()
                .deliveryMissedDetailId(new DeliveryMissedDetailId(deliveryMissed.deliveryMissedDetailId().value()))
                .shipmentId(deliveryMissed.shipmentId())
                .deliveryAttemptNumber(deliveryMissed.deliveryAttemptNumber().value())
                .plannedDeliveryDate(deliveryMissed.plannedDeliveryDate())
                .newProposedDate(deliveryMissed.newProposedDate())
                .addressChanged(deliveryMissed.deliveryInstruction() == DeliveryInstruction.NEW_ADDRESS)
                .suggestedAction(deliveryMissed.suggestedAction().name())
                .incidentReport(deliveryMissed.incidentReport().value())
                .created(deliveryMissed.created())
                .build();
    }
}
