package com.warehouse.logisticsdelivery.application.service;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.logisticsdelivery.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsdelivery.domain.event.DeliveryModified;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;

import java.util.ArrayList;
import java.util.List;

public class CourierWorkReassigner {

    private final DeliveryFinder deliveryFinder;

    private final DeliveryChangeService deliveryChangeService;

    public CourierWorkReassigner(final DeliveryFinder deliveryFinder,
                                 final DeliveryChangeService deliveryChangeService) {
        this.deliveryFinder = deliveryFinder;
        this.deliveryChangeService = deliveryChangeService;
    }

    public List<DeliveryId> reassign(final ReassignCourierWorkCommand command) {
        final List<DeliveryId> changed = new ArrayList<>();
        for (final DeliveryId deliveryId : command.deliveryIds()) {
            final Delivery delivery = this.deliveryFinder.get(deliveryId);
            final DeliverySnapshot previousSnapshot = delivery.snapshot();
            delivery.transferToSupplier(command.currentSupplierId(), command.nextSupplierId(),
                    command.nextVehicleId());
            final DeliverySnapshot snapshot = this.deliveryChangeService.saveChanged(delivery, previousSnapshot,
                    DeliveryModified::new);
            if (!previousSnapshot.equals(snapshot)) {
                changed.add(deliveryId);
            }
        }
        return changed;
    }
}
