package com.warehouse.auth.application.port.primary.result;

import com.warehouse.auth.domain.model.OrganizationUser;

public record CurrentUserAuthentication(String jwtToken, OrganizationUser user) {
}
