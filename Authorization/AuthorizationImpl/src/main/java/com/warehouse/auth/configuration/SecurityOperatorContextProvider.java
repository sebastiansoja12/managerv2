package com.warehouse.auth.configuration;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.commonassets.repository.TenantContextProvider;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityOperatorContextProvider implements TenantContextProvider {

    @Override
    public Optional<TenantDetails> currentContext() {
        return currentAuthentication().map(authentication -> new TenantDetails(
                authentication.getOperatorId(),
                authentication.getPrincipal() instanceof final UserId userId ? userId : null,
                authentication.getDepartmentId()));
    }

    private Optional<UsernameTenantPasswordAuthenticationToken> currentAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(UsernameTenantPasswordAuthenticationToken.class::isInstance)
                .map(UsernameTenantPasswordAuthenticationToken.class::cast);
    }
}
