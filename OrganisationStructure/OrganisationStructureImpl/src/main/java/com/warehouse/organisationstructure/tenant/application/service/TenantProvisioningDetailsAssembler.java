package com.warehouse.organisationstructure.tenant.application.service;

import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantProvisioningDetails;

public class TenantProvisioningDetailsAssembler {

    public TenantProvisioningDetails assemble(final CreateTenantCommand command) {
        final CreateTenantCommand.FirstDepartment firstDepartment = command.firstDepartment();
        final TenantProvisioningDetails.FirstDepartment provisioningDepartment =
                new TenantProvisioningDetails.FirstDepartment(
                        firstDepartment.departmentCode(),
                        firstDepartment.city(),
                        firstDepartment.street(),
                        firstDepartment.postalCode(),
                        firstDepartment.countryCode(),
                        firstDepartment.openingHours(),
                        firstDepartment.departmentType()
                );
        return new TenantProvisioningDetails(
                command.userFirstName(),
                command.userLastName(),
                command.username(),
                command.password(),
                command.language(),
                command.email(),
                command.geocodingConfiguration(),
                provisioningDepartment
        );
    }
}
