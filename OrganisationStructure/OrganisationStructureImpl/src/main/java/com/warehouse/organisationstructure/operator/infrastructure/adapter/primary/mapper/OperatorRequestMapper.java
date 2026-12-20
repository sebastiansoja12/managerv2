package com.warehouse.organisationstructure.operator.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.organisationstructure.api.dto.CreateOperatorApiRequest;
import com.warehouse.organisationstructure.api.dto.FirstDepartmentDto;
import com.warehouse.organisationstructure.api.dto.OperatorGeocodingConfigurationDto;
import com.warehouse.organisationstructure.api.dto.UpdateOperatorApiRequest;
import com.warehouse.organisationstructure.operator.application.port.primary.command.CreateOperatorCommand;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorStatus;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorGeocodingConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.primary.mapper.OperatorConfigurationDtoMapper;

public final class OperatorRequestMapper {

    private OperatorRequestMapper() {
    }

    public static CreateOperatorCommand toCommand(final CreateOperatorApiRequest request) {
        return new CreateOperatorCommand(
                request.userFirstName(),
                request.userLastName(),
                request.username(),
                request.password(),
                request.language(),
                request.email(),
                TaxId.of(request.taxId()),
                request.supportsLockers(),
                request.supportsInternationalShipping(),
                request.supportsCashOnDelivery(),
                request.contactPhone(),
                request.contactEmail(),
                request.companyName(),
                request.contractStartDate(),
                request.contractEndDate(),
                request.foundedDate(),
                OperatorConfigurationDtoMapper.toModelConfiguration(request.configuration()),
                toGeocodingConfiguration(request.geocodingConfiguration()),
                toFirstDepartment(request.firstDepartment())
        );
    }

    public static UpdateOperatorCommand toCommand(final UpdateOperatorApiRequest request) {
        return new UpdateOperatorCommand(
                TaxId.of(request.taxId()),
                request.supportsLockers(),
                request.supportsInternationalShipping(),
                request.supportsCashOnDelivery(),
                request.contactPhone(),
                request.contactEmail(),
                request.companyName(),
                request.contractStartDate(),
                request.contractEndDate(),
                request.foundedDate(),
                OperatorConfigurationDtoMapper.toModelConfiguration(request.configuration()),
                request.status() == null ? OperatorStatus.ACTIVE : OperatorStatus.valueOf(request.status().name())
        );
    }

    private static OperatorGeocodingConfiguration toGeocodingConfiguration(
            final OperatorGeocodingConfigurationDto configuration) {
        if (configuration == null) {
            return null;
        }
        return new OperatorGeocodingConfiguration(
                configuration.apiUserName(),
                configuration.apiPassword(),
                configuration.apiKey(),
                configuration.clientNumber(),
                configuration.accessToken(),
                configuration.refreshToken(),
                configuration.enabled(),
                configuration.provider()
        );
    }

    private static CreateOperatorCommand.FirstDepartment toFirstDepartment(
            final FirstDepartmentDto firstDepartment) {
        if (firstDepartment == null) {
            return null;
        }
        return new CreateOperatorCommand.FirstDepartment(
                firstDepartment.departmentCode(),
                firstDepartment.city(),
                firstDepartment.street(),
                firstDepartment.postalCode(),
                firstDepartment.countryCode(),
                firstDepartment.openingHours(),
                firstDepartment.departmentType()
        );
    }
}
