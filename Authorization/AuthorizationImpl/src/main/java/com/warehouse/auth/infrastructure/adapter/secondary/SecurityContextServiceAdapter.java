package com.warehouse.auth.infrastructure.adapter.secondary;

import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.auth.application.port.secondary.SecurityContextServicePort;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;

public class SecurityContextServiceAdapter implements SecurityContextServicePort {

    @Override
    public UserId currentUserId() {
        return (UserId) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @Override
    public OperatorId currentOperatorId() {
        final UsernameTenantPasswordAuthenticationToken authentication =
                (UsernameTenantPasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
        return authentication.getOperatorId();
    }

    @Override
    public void clear() {
        SecurityContextHolder.clearContext();
    }
}
