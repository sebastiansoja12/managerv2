package com.warehouse.organisationstructure.operator.application.service;

import com.warehouse.organisationstructure.operator.application.port.primary.command.CreateOperatorCommand;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorProvisioningDetails;

public class OperatorProvisioningDetailsAssembler {

    public OperatorProvisioningDetails assemble(final CreateOperatorCommand command) {
        final CreateOperatorCommand.FirstDepartment firstDepartment = command.firstDepartment();
        final OperatorProvisioningDetails.FirstDepartment provisioningDepartment =
                new OperatorProvisioningDetails.FirstDepartment(
                        firstDepartment.departmentCode(),
                        firstDepartment.city(),
                        firstDepartment.street(),
                        firstDepartment.postalCode(),
                        firstDepartment.countryCode(),
                        firstDepartment.openingHours(),
                        firstDepartment.departmentType()
                );
        return new OperatorProvisioningDetails(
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
