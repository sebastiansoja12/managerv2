package com.warehouse.handovertoken.infrastructure.adapter.secondary.mapper;

import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.entity.HandoverTokenEntity;

public class HandoverTokenPersistenceMapper {

    public HandoverTokenEntity toEntity(final HandoverToken handoverToken) {
        return new HandoverTokenEntity(handoverToken.state());
    }

    public HandoverToken toDomain(final HandoverTokenEntity handoverTokenEntity) {
        return HandoverToken.rehydrate(handoverTokenEntity.toState());
    }
}
