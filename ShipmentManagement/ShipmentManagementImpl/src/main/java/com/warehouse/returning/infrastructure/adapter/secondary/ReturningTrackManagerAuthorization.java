package com.warehouse.returning.infrastructure.adapter.secondary;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.ServiceTokenApiService;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.returning.domain.vo.ClientReturnRequester;

public class ReturningTrackManagerAuthorization {

    private static final String BEARER = "Bearer ";

    private final CurrentUserApiService currentUserApiService;

    private final ServiceTokenApiService serviceTokenApiService;

    public ReturningTrackManagerAuthorization(final CurrentUserApiService currentUserApiService,
                                              final ServiceTokenApiService serviceTokenApiService) {
        this.currentUserApiService = currentUserApiService;
        this.serviceTokenApiService = serviceTokenApiService;
    }

    public String bearerToken() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof UsernameTenantPasswordAuthenticationToken token
                && ClientReturnRequester.USER_ID.equals(token.getPrincipal())) {
            return BEARER + serviceTokenApiService.issueReturnRequestToken(token.getOperatorId(),
                    token.getDepartmentId());
        }
        return BEARER + currentUserApiService.getCurrentUserAuthentication().jwtToken();
    }
}
