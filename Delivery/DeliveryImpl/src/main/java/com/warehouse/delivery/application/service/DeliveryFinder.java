package com.warehouse.delivery.application.service;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.domain.exception.DeliveryAlreadyExistsException;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

import java.util.Optional;
import java.util.Set;

public class DeliveryFinder {

    private final DeliveryRepository deliveryRepository;

    public DeliveryFinder(final DeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    public Delivery get(final DeliveryId deliveryId) {
        return this.deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery " + deliveryId.getId() + " was not found"));
    }

    public Optional<Delivery> findActive(final DeliveryTarget target) {
        return this.deliveryRepository.findActiveByTarget(target);
    }

    public void ensureDoesNotExist(final DeliveryTarget target) {
        if (!this.deliveryRepository.findTargetIdsWithCurrentDelivery(target.type(), Set.of(target.id())).isEmpty()) {
            throw new DeliveryAlreadyExistsException("Delivery for target " + target.id() + " already exists");
        }
    }
}
