package com.warehouse.returntoken.infrastructure.adapter.secondary.mapper;

import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenState;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenEntity;

public class ReturnTokenPersistenceMapper {

    public ReturnTokenEntity toEntity(final ReturnToken returnToken) {
        return new ReturnTokenEntity(returnToken.state());
    }

    public ReturnToken toDomain(final ReturnTokenEntity returnTokenEntity) {
        return ReturnToken.rehydrate(new ReturnTokenState(
                returnTokenEntity.getReturnTokenId(), returnTokenEntity.getTokenDigest(), returnTokenEntity.getShipmentId(),
                returnTokenEntity.getDepartmentId(), returnTokenEntity.getOperatorId(), returnTokenEntity.getStatus(),
                returnTokenEntity.getFailedAttempts(), returnTokenEntity.getExpiresAt(), returnTokenEntity.getCreatedAt(),
                returnTokenEntity.getUpdatedAt(), returnTokenEntity.getConsumedAt(), returnTokenEntity.getRevokedAt(),
                returnTokenEntity.getLockedAt(), returnTokenEntity.getRevocationReason(), returnTokenEntity.getIssuedBy(),
                returnTokenEntity.getRedeemedBy(), returnTokenEntity.getRevokedBy(), returnTokenEntity.getVersion()));
    }
}
