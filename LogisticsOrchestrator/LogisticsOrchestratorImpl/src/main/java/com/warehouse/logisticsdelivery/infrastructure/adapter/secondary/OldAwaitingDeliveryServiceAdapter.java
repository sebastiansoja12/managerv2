package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.application.port.secondary.AssignmentCandidate;
import com.warehouse.logisticsdelivery.application.port.secondary.AwaitingCourierDelivery;
import com.warehouse.logisticsdelivery.application.port.secondary.AwaitingCourierQuery;
import com.warehouse.logisticsdelivery.application.port.secondary.AwaitingDeliveryServicePort;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.application.service.AwaitingDeliveryAssigner;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.Courier;

import java.util.List;

public class OldAwaitingDeliveryServiceAdapter implements AwaitingDeliveryServicePort {

    private final DeliveryRepository deliveryRepository;

    private final AwaitingDeliveryAssigner awaitingDeliveryAssigner;

    public OldAwaitingDeliveryServiceAdapter(final DeliveryRepository deliveryRepository,
                                             final AwaitingDeliveryAssigner awaitingDeliveryAssigner) {
        this.deliveryRepository = deliveryRepository;
        this.awaitingDeliveryAssigner = awaitingDeliveryAssigner;
    }

    @Override
    public List<AssignmentCandidate> findAwaitingCourier(final AwaitingCourierQuery query) {
        return this.deliveryRepository.findAwaitingCourier(query).stream()
                .map(this::toCandidate)
                .toList();
    }

    @Override
    public boolean assignCourier(final AssignmentCandidate candidate, final Courier courier) {
        return this.awaitingDeliveryAssigner.assign(candidate, courier);
    }

    @Override
    public long countActiveBySupplier(final SupplierId supplierId) {
        return this.deliveryRepository.countActiveBySupplier(supplierId);
    }

    private AssignmentCandidate toCandidate(final AwaitingCourierDelivery awaitingCourierDelivery) {
        final Delivery delivery = awaitingCourierDelivery.delivery();
        return new AssignmentCandidate(delivery.getDeliveryId(), delivery.getShipmentId(), delivery.getVersion(),
                delivery.isInDestinationDepartment(), delivery.isAwaitingCourierAtDestination(),
                awaitingCourierDelivery.position());
    }
}
