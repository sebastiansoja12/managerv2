package com.warehouse.delivery.infrastructure.adapter.secondary.mapper;

import com.warehouse.delivery.domain.vo.DeliveryRelation;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryRelationEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryRelationKey;

public class DeliveryRelationEntityMapper {

    public DeliveryRelationEntity toEntity(final DeliveryRelation relation) {
        return new DeliveryRelationEntity(new DeliveryRelationKey(relation.earlierDeliveryId(),
                relation.laterDeliveryId(), relation.type()), relation.createdAt());
    }

    public DeliveryRelation toDomain(final DeliveryRelationEntity entity) {
        return new DeliveryRelation(entity.getId().earlierDeliveryId(), entity.getId().laterDeliveryId(),
                entity.getId().type(), entity.getCreatedAt());
    }
}
