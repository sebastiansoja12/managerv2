package com.warehouse.auth.application.service;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.application.port.primary.UserPort;
import com.warehouse.auth.application.port.primary.result.CurrentUserAuthentication;
import com.warehouse.commonassets.identificator.UserId;

public class CurrentUserAuthenticationService {

    private final AuthenticationService authenticationService;

    private final UserPort userPort;

    private final JwtService jwtService;

    public CurrentUserAuthenticationService(final AuthenticationService authenticationService,
                                            final UserPort userPort,
                                            final JwtService jwtService) {
        this.authenticationService = authenticationService;
        this.userPort = userPort;
        this.jwtService = jwtService;
    }

    public CurrentUserAuthentication getCurrentUserAuthentication() {
        final OrganizationUser user = getCurrentUser();
        final String jwtToken = jwtService.generateToken(user);
        return new CurrentUserAuthentication(jwtToken, user);
    }

    public UserId getCurrentUserId() {
        return authenticationService.currentUserId();
    }

    public OrganizationUser getCurrentUser() {
        final UserId userId = getCurrentUserId();
        return userPort.findUser(userId);
    }
}
