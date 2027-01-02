package com.warehouse.delivery.application.service;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.domain.enumeration.DeliveryFailure;
import com.warehouse.delivery.domain.exception.DeliveryAlreadyExistsException;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

import java.util.List;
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

    public List<Delivery> find(final DepartmentId departmentId, final SupplierId supplierId,
                               final int offset, final int limit) {
        if (supplierId != null) {
            return this.deliveryRepository.findBySupplier(supplierId, offset, limit);
        }
        if (departmentId != null) {
            return this.deliveryRepository.findByDepartment(departmentId, offset, limit);
        }
        return this.deliveryRepository.findRecent(offset, limit);
    }

    public List<Delivery> findCollected(final SupplierId supplierId, final int offset, final int limit) {
        return this.deliveryRepository.findCollectedBy(supplierId, offset, limit);
    }

    public Optional<Delivery> findActive(final DeliveryTarget target) {
        return this.deliveryRepository.findActiveByTarget(target);
    }

    public Optional<Delivery> findLatest(final DeliveryTarget target) {
        return this.deliveryRepository.findByTarget(target).stream().findFirst();
    }

    public Optional<Delivery> findOpen(final DeliveryTarget target) {
        return Optional.of(getLatest(target)).filter(Delivery::isOpen);
    }

    public void ensureNoCurrent(final DeliveryTarget target) {
        if (!this.deliveryRepository.findTargetIdsWithCurrentDelivery(target.type(), Set.of(target.id())).isEmpty()) {
            throw new DeliveryAlreadyExistsException(DeliveryFailure.ALREADY_EXISTS.message());
        }
    }

    public Delivery getLatest(final DeliveryTarget target) {
        return findLatest(target).orElseThrow(() -> new DeliveryNotFoundException("Delivery for target " + target.id()
                + " was not found"));
    }
}
