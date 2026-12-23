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
    private final TenantContext operatorContext;

    public DeviceOwnerLookup(final UserService userService,
                             final DepartmentRepository departmentRepository,
                             final TenantContext operatorContext) {
        this.userService = userService;
        this.departmentRepository = departmentRepository;
        this.operatorContext = operatorContext;
    }

    public Optional<Username> findUsername(final TenantId operatorId, final UserId userId) {
        if (operatorId == null || userId == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(this.operatorContext.runAs(operatorId,
                    () -> this.userService.findByUserId(userId).username()));
        } catch (final RuntimeException exception) {
            return Optional.empty();
        }
    }

    public Optional<DepartmentId> findDepartmentId(final TenantId operatorId, final DepartmentCode departmentCode) {
        if (operatorId == null || departmentCode == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(this.operatorContext.runAs(operatorId,
                    () -> this.departmentRepository.findByDepartmentCode(departmentCode).getDepartmentId()));
        } catch (final RuntimeException exception) {
            return Optional.empty();
        }
    }
}
