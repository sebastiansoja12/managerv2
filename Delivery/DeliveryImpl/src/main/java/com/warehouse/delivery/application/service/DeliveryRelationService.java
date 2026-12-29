package com.warehouse.delivery.application.service;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.domain.enumeration.DeliveryRelationType;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.vo.DeliveryRelation;

import java.time.LocalDateTime;
import java.util.List;

public class DeliveryRelationService {

    private final DeliveryRelationRepository deliveryRelationRepository;

    public DeliveryRelationService(final DeliveryRelationRepository deliveryRelationRepository) {
        this.deliveryRelationRepository = deliveryRelationRepository;
    }

    public void link(final DeliveryId earlierId, final DeliveryId laterId, final DeliveryRelationType type) {
        if (find(earlierId).stream().noneMatch(relation -> relation.connects(earlierId, laterId, type))) {
            this.deliveryRelationRepository.save(new DeliveryRelation(earlierId, laterId, type,
                    LocalDateTime.now()));
        }
    }

    public DeliveryId getLaterDeliveryId(final DeliveryId earlierId, final DeliveryRelationType type) {
        return find(earlierId).stream()
                .filter(relation -> relation.type() == type && relation.earlierDeliveryId().equals(earlierId))
                .map(DeliveryRelation::laterDeliveryId)
                .findFirst()
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery following " + earlierId.getId()
                        + " was not found"));
    }

    public List<DeliveryRelation> find(final DeliveryId deliveryId) {
        return this.deliveryRelationRepository.findByDeliveryId(deliveryId);
    }
}
