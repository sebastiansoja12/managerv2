package com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.dto.TenantDto;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import com.warehouse.organisationstructure.api.dto.TenantStatusDto;
import com.warehouse.organisationstructure.tenant.application.port.primary.result.TenantView;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper.TenantConfigurationDtoMapper;

public final class TenantResponseMapper {

    private TenantResponseMapper() {
    }

    public static TenantDto toDto(final TenantView view) {
        if (view == null) {
            return null;
        }
        final TenantSnapshot tenant = view.tenant();
        return new TenantDto(
                tenant.tenantId(),
                tenant.registeringUserId(),
                tenant.taxId(),
                tenant.supportsLockers(),
                tenant.supportsInternationalShipping(),
                tenant.supportsCashOnDelivery(),
                tenant.contactPhone(),
                tenant.contactEmail(),
                tenant.companyName(),
                tenant.contractStartDate(),
                tenant.contractEndDate(),
                tenant.foundedDate(),
                TenantConfigurationDtoMapper.toDtoConfiguration(view.configuration()),
                toDtoStatus(tenant.status()),
                tenant.createdAt(),
                tenant.updatedAt()
        );
    }

    public static TenantIdDto toDtoId(final TenantId tenantId) {
        return new TenantIdDto(tenantId.value());
    }

    private static TenantStatusDto toDtoStatus(final TenantStatus status) {
        return TenantStatusDto.valueOf(status.name());
    }
}
