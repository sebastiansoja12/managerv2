package com.warehouse.auth.application.service;

import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.model.RolePermission;

import java.util.Set;

public interface RolePermissionService {
    RolePermission findByName(final String name);
    Set<RolePermission> findAllAdminPermissions();
    Set<RolePermission> findAllManagerPermissions();
    Set<RolePermission> findAllSupplierPermissions();
    Set<RolePermission> findForRole(final OrganizationUser.Role role);
}
