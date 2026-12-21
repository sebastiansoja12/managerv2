package com.warehouse.auth.infrastructure.adapter.secondary;

import java.util.Set;

import com.warehouse.auth.domain.model.RolePermission;
import com.warehouse.auth.application.port.secondary.RolePermissionRepository;
import com.warehouse.auth.domain.vo.RolePermissionId;
import com.warehouse.commonassets.enumeration.UserPermission;

public class RolePermissionRepositoryImpl implements RolePermissionRepository {
    
    private final RolePermissionReadRepository rolePermissionReadRepository;
    
    public RolePermissionRepositoryImpl(final RolePermissionReadRepository rolePermissionReadRepository) {
        this.rolePermissionReadRepository = rolePermissionReadRepository;
    }
    
	@Override
	public RolePermission findByName(final String name) {
		return rolePermissionReadRepository.findByName(name)
                .map(role -> new RolePermission(new RolePermissionId(role.getId()), UserPermission.valueOf(role.getName())))
				.orElse(null);
	}

    @Override
    public Set<RolePermission> findAllAdminPermissions() {
		final Set<RolePermission> rolePermissions = findAll();
        return rolePermissions.stream().filter(RolePermission::isAdmin).collect(java.util.stream.Collectors.toSet());
    }

    @Override
    public Set<RolePermission> findAllManagerPermissions() {
        final Set<RolePermission> rolePermissions = findAll();
        return rolePermissions.stream().filter(RolePermission::isManager).collect(java.util.stream.Collectors.toSet());
    }

    @Override
    public Set<RolePermission> findAllSupplierPermissions() {
        final Set<RolePermission> rolePermissions = findAll();
        return rolePermissions.stream().filter(RolePermission::isSupplier).collect(java.util.stream.Collectors.toSet());
    }

    private Set<RolePermission> findAll() {
        return rolePermissionReadRepository.findAll().stream().map(
                        role -> new RolePermission(new RolePermissionId(role.getId()), UserPermission.valueOf(role.getName())))
                .collect(java.util.stream.Collectors.toSet());
    }
}
