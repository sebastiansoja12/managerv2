package com.warehouse.auth.infrastructure.adapter.secondary.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.warehouse.auth.domain.model.OrganizationUser;

public final class GrantedAuthorityMapper {

    private GrantedAuthorityMapper() {
    }

    public static Set<GrantedAuthority> map(final OrganizationUser user) {
        return user.permissionNames().stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }
}
