package com.warehouse.terminal.infrastructure.adapter.primary;

import java.util.Optional;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.domain.port.secondary.DepartmentRepository;
import com.warehouse.terminal.domain.service.UserService;

public class DeviceOwnerLookup {

    private final UserService userService;
    private final DepartmentRepository departmentRepository;
    private final TenantContext tenantContext;

    public DeviceOwnerLookup(final UserService userService,
                             final DepartmentRepository departmentRepository,
                             final TenantContext tenantContext) {
        this.userService = userService;
        this.departmentRepository = departmentRepository;
        this.tenantContext = tenantContext;
    }

    public Optional<Username> findUsername(final TenantId tenantId, final UserId userId) {
        if (tenantId == null || userId == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(this.tenantContext.runAs(tenantId,
                    () -> this.userService.findByUserId(userId).username()));
        } catch (final RuntimeException exception) {
            return Optional.empty();
        }
    }

    public Optional<DepartmentId> findDepartmentId(final TenantId tenantId, final DepartmentCode departmentCode) {
        if (tenantId == null || departmentCode == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(this.tenantContext.runAs(tenantId,
                    () -> this.departmentRepository.findByDepartmentCode(departmentCode).getDepartmentId()));
        } catch (final RuntimeException exception) {
            return Optional.empty();
        }
    }
}
