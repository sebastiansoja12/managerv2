package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.department.api.event.TenantInitialDepartmentCreateEvent;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantProvisioningDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

public final class TenantDepartmentNotifyMapper {

    private TenantDepartmentNotifyMapper() {
    }

    public static TenantInitialDepartmentCreateEvent toEvent(final TenantSnapshot snapshot,
                                                               final UserId adminUserId) {
        final TenantProvisioningDetails.FirstDepartment firstDepartment = snapshot.provisioningDetails().firstDepartment();
        return new TenantInitialDepartmentCreateEvent(
                snapshot.tenantId(),
                adminUserId,
                new DepartmentCode(firstDepartment.departmentCode()),
                snapshot.companyName(),
                snapshot.taxId().value(),
                snapshot.contactPhone(),
                snapshot.contactEmail(),
                firstDepartment.city(),
                firstDepartment.street(),
                firstDepartment.postalCode(),
                firstDepartment.countryCode(),
                firstDepartment.openingHours(),
                firstDepartment.departmentType()
        );
    }
}
