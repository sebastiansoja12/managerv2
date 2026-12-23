package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantCourierCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantDepartmentCommand;
import com.warehouse.platformadministration.application.port.primary.command.CreateTenantUserCommand;
import com.warehouse.platformadministration.domain.vo.TenantCourier;
import com.warehouse.platformadministration.domain.vo.TenantDepartment;
import com.warehouse.platformadministration.domain.vo.TenantUser;

import java.util.List;

public interface TenantDirectoryPort {

    List<TenantUser> findUsers(final TenantId tenantId);

    UserId createUser(final TenantId tenantId, final CreateTenantUserCommand command);

    List<TenantDepartment> findDepartments(final TenantId tenantId);

    DepartmentCode createDepartment(final TenantId tenantId, final CreateTenantDepartmentCommand command);

    List<TenantCourier> findCouriers(final TenantId tenantId);

    SupplierCode createCourier(final TenantId tenantId, final CreateTenantCourierCommand command);
}
