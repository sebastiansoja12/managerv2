package com.warehouse.auth.infrastructure.adapter.secondary.mapper;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.UserEntity;

public abstract class UserRoleMapper {

    public static OrganizationUser.Role map(final UserEntity.Role role) {
        return switch (role) {
            case ADMIN -> OrganizationUser.Role.ADMIN;
            case USER -> OrganizationUser.Role.USER;
            case MANAGER -> OrganizationUser.Role.MANAGER;
            case SUPPLIER -> OrganizationUser.Role.SUPPLIER;
            case WAREHOUSE -> OrganizationUser.Role.WAREHOUSE;
            case SUPERADMIN -> OrganizationUser.Role.SUPERADMIN;
            case BUSINESS_CUSTOMER -> OrganizationUser.Role.BUSINESS_CUSTOMER;
            default -> throw new IllegalArgumentException("Unknown role: " + role);
        };
    }

    public static UserEntity.Role map(final OrganizationUser.Role role) {
        return switch (role) {
            case ADMIN -> UserEntity.Role.ADMIN;
            case USER -> UserEntity.Role.USER;
            case MANAGER -> UserEntity.Role.MANAGER;
            case SUPPLIER -> UserEntity.Role.SUPPLIER;
            case WAREHOUSE -> UserEntity.Role.WAREHOUSE;
            case SUPERADMIN -> UserEntity.Role.SUPERADMIN;
            case BUSINESS_CUSTOMER -> UserEntity.Role.BUSINESS_CUSTOMER;
            default -> throw new IllegalArgumentException("Unknown role: " + role);
        };
    }
}
