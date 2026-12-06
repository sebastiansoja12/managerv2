package com.warehouse.returning.infrastructure.adapter.secondary.security;

import com.warehouse.returning.domain.vo.DecodedApiOperator;
import com.warehouse.returning.domain.vo.OperatorId;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class CurrentUserService {

    public DecodedApiOperator currentOperator() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getPrincipal)
                .filter(DecodedApiOperator.class::isInstance)
                .map(DecodedApiOperator.class::cast)
                .filter(operator -> operator.operatorId() != null)
                .orElseThrow(() -> new IllegalArgumentException("Operator ID is required"));
    }

    public OperatorId currentOperatorId() {
        return currentOperator().operatorId();
    }

    public Optional<String> accessToken() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getCredentials)
                .filter(String.class::isInstance)
                .map(String.class::cast);
    }
}
