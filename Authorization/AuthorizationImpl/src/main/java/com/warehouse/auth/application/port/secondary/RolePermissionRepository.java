package com.warehouse.auth.application.port.secondary;

import com.warehouse.auth.domain.model.RolePermission;

import java.util.Set;

public interface RolePermissionRepository {
    RolePermission findByName(final String name);

    Set<RolePermission> findAllAdminPermissions();

    Set<RolePermission> findAllManagerPermissions();

    Set<RolePermission> findAllSupplierPermissions();
}
