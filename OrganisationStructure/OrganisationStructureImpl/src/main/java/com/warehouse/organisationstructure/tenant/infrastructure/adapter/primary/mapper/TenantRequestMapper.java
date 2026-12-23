package com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.organisationstructure.api.dto.CreateTenantApiRequest;
import com.warehouse.organisationstructure.api.dto.FirstDepartmentDto;
import com.warehouse.organisationstructure.api.dto.TenantGeocodingConfigurationDto;
import com.warehouse.organisationstructure.api.dto.UpdateTenantApiRequest;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantGeocodingConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper.TenantConfigurationDtoMapper;

public final class TenantRequestMapper {

    private TenantRequestMapper() {
    }

    public static CreateTenantCommand toCommand(final CreateTenantApiRequest request) {
        return new CreateTenantCommand(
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
                TenantConfigurationDtoMapper.toModelConfiguration(request.configuration()),
                toGeocodingConfiguration(request.geocodingConfiguration()),
                toFirstDepartment(request.firstDepartment())
        );
    }

    public static UpdateTenantCommand toCommand(final UpdateTenantApiRequest request) {
        return new UpdateTenantCommand(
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
                TenantConfigurationDtoMapper.toModelConfiguration(request.configuration()),
                request.status() == null ? TenantStatus.ACTIVE : TenantStatus.valueOf(request.status().name())
        );
    }

    private static TenantGeocodingConfiguration toGeocodingConfiguration(
            final TenantGeocodingConfigurationDto configuration) {
        if (configuration == null) {
            return null;
        }
        return new TenantGeocodingConfiguration(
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

    private static CreateTenantCommand.FirstDepartment toFirstDepartment(
            final FirstDepartmentDto firstDepartment) {
        if (firstDepartment == null) {
            return null;
        }
        return new CreateTenantCommand.FirstDepartment(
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
