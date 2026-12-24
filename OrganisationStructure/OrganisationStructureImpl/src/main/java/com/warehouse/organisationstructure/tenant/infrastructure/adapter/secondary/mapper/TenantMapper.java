package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.mapper;

import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantState;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.entity.TenantEntity;

public final class TenantMapper {

    private TenantMapper() {
    }

    public static Tenant toModel(final TenantEntity entity) {
        if (entity == null) {
            return null;
        }
        return Tenant.rehydrate(new TenantState(
                entity.getTenantId(),
                entity.getRegisteringUserId(),
                new TenantDetails(
                        entity.getTaxId(),
                        entity.isSupportsLockers(),
                        entity.isSupportsInternationalShipping(),
                        entity.isSupportsCashOnDelivery(),
                        entity.getContactPhone(),
                        entity.getContactEmail(),
                        entity.getCompanyName(),
                        entity.getContractStartDate(),
                        entity.getContractEndDate(),
                        entity.getFoundedDate()
                ),
                null,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        ));
    }

    public static TenantEntity toEntity(final Tenant tenant) {
        return new TenantEntity(
                tenant.getTenantId(),
                tenant.getRegisteringUserId(),
                tenant.getTaxId(),
                tenant.isSupportsLockers(),
                tenant.isSupportsInternationalShipping(),
                tenant.isSupportsCashOnDelivery(),
                tenant.getContactPhone(),
                tenant.getContactEmail(),
                tenant.getCompanyName(),
                tenant.getContractStartDate(),
                tenant.getContractEndDate(),
                tenant.getFoundedDate(),
                tenant.getStatus(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
    }
}
