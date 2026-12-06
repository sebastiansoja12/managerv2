package com.warehouse.returning.infrastructure.adapter.primary;

import com.warehouse.returning.configuration.JwtContext;
import com.warehouse.returning.infrastructure.adapter.primary.security.ApiKeyService;
import com.warehouse.returning.domain.vo.DecodedApiOperator;
import com.warehouse.returning.domain.vo.OperatorId;

/**
 * Operator of the current request, taken from the access token. Every lookup by a return id must be scoped by it,
 * otherwise one operator could read or change another operator's returns just by guessing ids.
 */
public class AuthenticatedOperator {

    private final ApiKeyService apiKeyService;

    public AuthenticatedOperator(final ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    public DecodedApiOperator require() {
        final DecodedApiOperator decodedApiOperator = this.apiKeyService.decodeJwt(JwtContext.getToken());
        if (decodedApiOperator == null || decodedApiOperator.operatorId() == null) {
            throw new IllegalArgumentException("Operator ID is required");
        }
        return decodedApiOperator;
    }

    public OperatorId requireOperatorId() {
        return require().operatorId();
    }
}
