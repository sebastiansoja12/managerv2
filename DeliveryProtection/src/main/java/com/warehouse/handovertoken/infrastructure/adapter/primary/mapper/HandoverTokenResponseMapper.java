package com.warehouse.handovertoken.infrastructure.adapter.primary.mapper;

import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;
import com.warehouse.handovertoken.infrastructure.adapter.primary.dto.HandoverTokenRedeemResponseDto;

public class HandoverTokenResponseMapper {

    public HandoverTokenRedeemResponseDto map(final HandoverTokenVerification verification) {
        return new HandoverTokenRedeemResponseDto(verification.name());
    }
}
