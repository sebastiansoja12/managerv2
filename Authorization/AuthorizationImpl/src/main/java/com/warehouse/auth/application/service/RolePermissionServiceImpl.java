package com.warehouse.auth.application.service;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.model.RolePermission;
import com.warehouse.auth.application.port.secondary.RolePermissionRepository;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class RolePermissionServiceImpl implements RolePermissionService {

    private final RolePermissionRepository rolePermissionRepository;

    public RolePermissionServiceImpl(final RolePermissionRepository rolePermissionRepository) {
        this.rolePermissionRepository = rolePermissionRepository;
    }

    @Override
    public RolePermission findByName(final String name) {
        return rolePermissionRepository.findByName(name);
    }

    @Override
    public Set<RolePermission> findAllAdminPermissions() {
        return rolePermissionRepository.findAllAdminPermissions();
    }

    @Override
    public Set<RolePermission> findAllManagerPermissions() {
        return rolePermissionRepository.findAllManagerPermissions();
    }

    @Override
    public Set<RolePermission> findAllSupplierPermissions() {
        return rolePermissionRepository.findAllSupplierPermissions();
    }

    @Override
    public Set<RolePermission> findForRole(final OrganizationUser.Role role) {
        return switch (role) {
            case SUPERADMIN, ADMIN -> findAllAdminPermissions();
            case MANAGER -> findAllManagerPermissions();
            case SUPPLIER -> findAllSupplierPermissions();
            case USER, BUSINESS_CUSTOMER, WAREHOUSE -> Set.of();
        };
    }
}
