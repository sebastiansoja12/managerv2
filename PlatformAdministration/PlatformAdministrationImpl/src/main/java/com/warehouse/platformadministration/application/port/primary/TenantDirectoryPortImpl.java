package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantCourierCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantDepartmentCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.platformadministration.application.port.secondary.TenantCourierServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDepartmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantCourier;
import com.warehouse.platformadministration.domain.vo.TenantDepartment;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class TenantDirectoryPortImpl implements TenantDirectoryPort {

    private static final Logger log = LoggerFactory.getLogger(TenantDirectoryPortImpl.class);

    private final TenantServicePort tenantServicePort;

    private final TenantUserServicePort tenantUserServicePort;

    private final TenantDepartmentServicePort tenantDepartmentServicePort;

    private final TenantCourierServicePort tenantCourierServicePort;

    public TenantDirectoryPortImpl(final TenantServicePort tenantServicePort,
                                     final TenantUserServicePort tenantUserServicePort,
                                     final TenantDepartmentServicePort tenantDepartmentServicePort,
                                     final TenantCourierServicePort tenantCourierServicePort) {
        this.tenantServicePort = tenantServicePort;
        this.tenantUserServicePort = tenantUserServicePort;
        this.tenantDepartmentServicePort = tenantDepartmentServicePort;
        this.tenantCourierServicePort = tenantCourierServicePort;
    }

    @Override
    public List<TenantUser> findUsers(final TenantId tenantId) {
        return tenantUserServicePort.findAll(scope(tenantId));
    }

    @Override
    public UserId createUser(final TenantId tenantId, final CreateTenantUserCommand command) {
        final UserId userId = tenantUserServicePort.create(scope(tenantId), command);
        log.info("Platform owner created user {} for tenant {}", userId.value(), tenantId.value());
        return userId;
    }

    @Override
    public List<TenantDepartment> findDepartments(final TenantId tenantId) {
        return tenantDepartmentServicePort.findAll(scope(tenantId));
    }

    @Override
    public DepartmentCode createDepartment(final TenantId tenantId, final CreateTenantDepartmentCommand command) {
        final DepartmentCode departmentCode = tenantDepartmentServicePort.create(scope(tenantId), command);
        log.info("Platform owner created department {} for tenant {}", departmentCode.getValue(), tenantId.value());
        return departmentCode;
    }

    @Override
    public List<TenantCourier> findCouriers(final TenantId tenantId) {
        return tenantCourierServicePort.findAll(scope(tenantId));
    }

    @Override
    public SupplierCode createCourier(final TenantId tenantId, final CreateTenantCourierCommand command) {
        final SupplierCode supplierCode = tenantCourierServicePort.create(scope(tenantId), command);
        log.info("Platform owner created courier for tenant {}", tenantId.value());
        return supplierCode;
    }

    private TenantScope scope(final TenantId tenantId) {
        return tenantServicePort.findScope(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
    }
}
