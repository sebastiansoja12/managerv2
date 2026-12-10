package com.warehouse.returning.infrastructure.adapter.secondary.mapper;

import java.util.List;

import com.warehouse.returning.domain.vo.IssuedReturnToken;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ReturnTokenIssuanceResponseApi;

public final class ReturnTokenResponseMapper {

    private ReturnTokenResponseMapper() {
    }

    public static List<IssuedReturnToken> toIssuedReturnTokens(final ReturnTokenIssuanceResponseApi response) {
        return response.tokens()
                .stream()
                .map(token -> new IssuedReturnToken(new ShipmentId(token.shipmentId().value()),
                        new ReturnToken(token.token()), token.expiresAt()))
                .toList();
    }
}
