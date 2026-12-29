package com.warehouse.delivery.application.listener;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.enumeration.DeliveryRelationType;
import com.warehouse.delivery.domain.event.DeliveriesConsolidated;
import com.warehouse.delivery.domain.event.DeliveryResumed;
import org.springframework.context.event.EventListener;

public class DeliveryRelationListener {

    private final DeliveryRelationService deliveryRelationService;

    public DeliveryRelationListener(final DeliveryRelationService deliveryRelationService) {
        this.deliveryRelationService = deliveryRelationService;
    }

    @EventListener
    public void handle(final DeliveriesConsolidated event) {
        final DeliveryId consolidatingDeliveryId = event.getSnapshot().deliveryId();
        event.getConsolidatedDeliveryIds().forEach(consolidatedDeliveryId -> this.deliveryRelationService.link(
                consolidatedDeliveryId, consolidatingDeliveryId, DeliveryRelationType.CONSOLIDATION));
    }

    @EventListener
    public void handle(final DeliveryResumed event) {
        this.deliveryRelationService.link(event.getConsolidatedDeliveryId(), event.getSnapshot().deliveryId(),
                DeliveryRelationType.CONTINUATION);
    }
}
