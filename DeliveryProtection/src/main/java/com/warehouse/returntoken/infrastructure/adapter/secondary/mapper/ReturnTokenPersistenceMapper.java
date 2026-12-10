package com.warehouse.returntoken.infrastructure.adapter.secondary.mapper;

import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenEntity;

public class ReturnTokenPersistenceMapper {

    public ReturnTokenEntity toEntity(final ReturnToken returnToken) {
        return new ReturnTokenEntity(returnToken.state());
    }

    public ReturnToken toDomain(final ReturnTokenEntity returnTokenEntity) {
        return ReturnToken.rehydrate(returnTokenEntity.toState());
    }
}
