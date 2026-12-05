package com.warehouse.returntoken.infrastructure.adapter.secondary.mapper;

import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenEntity;

public class ReturnTokenPersistenceMapper {

    public ReturnTokenEntity toEntity(final ReturnToken returnToken) {
        return new ReturnTokenEntity(returnToken.getReturnTokenId(), returnToken.getTokenDigest(),
                returnToken.getShipmentId(), returnToken.getDepartmentId(), returnToken.getOperatorId(),
                returnToken.getStatus(), returnToken.getFailedAttempts(), returnToken.getExpiresAt(),
                returnToken.getCreatedAt(), returnToken.getUpdatedAt(), returnToken.getConsumedAt(),
                returnToken.getRevokedAt(), returnToken.getLockedAt(), returnToken.getRevocationReason(),
                returnToken.getIssuedBy(), returnToken.getRedeemedBy(), returnToken.getRevokedBy(),
                returnToken.getVersion());
    }

    public ReturnToken toDomain(final ReturnTokenEntity returnTokenEntity) {
        return new ReturnToken(returnTokenEntity.getReturnTokenId(), returnTokenEntity.getTokenDigest(),
                returnTokenEntity.getShipmentId(), returnTokenEntity.getDepartmentId(),
                returnTokenEntity.getOperatorId(), returnTokenEntity.getStatus(),
                returnTokenEntity.getFailedAttempts(), returnTokenEntity.getExpiresAt(),
                returnTokenEntity.getCreatedAt(), returnTokenEntity.getUpdatedAt(),
                returnTokenEntity.getConsumedAt(), returnTokenEntity.getRevokedAt(),
                returnTokenEntity.getLockedAt(), returnTokenEntity.getRevocationReason(),
                returnTokenEntity.getIssuedBy(), returnTokenEntity.getRedeemedBy(),
                returnTokenEntity.getRevokedBy(), returnTokenEntity.getVersion());
    }
}
