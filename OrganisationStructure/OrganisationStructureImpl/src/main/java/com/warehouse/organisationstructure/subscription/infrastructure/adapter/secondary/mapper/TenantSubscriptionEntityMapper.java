package com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.mapper;

import com.warehouse.organisationstructure.subscription.domain.model.TenantSubscription;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.entity.TenantSubscriptionEntity;

public final class TenantSubscriptionEntityMapper {

    private TenantSubscriptionEntityMapper() {
    }

    public static TenantSubscriptionEntity toEntity(final TenantSubscription tenantSubscription) {
        final TenantSubscriptionEntity entity = new TenantSubscriptionEntity(
                tenantSubscription.getTenantSubscriptionId(), tenantSubscription.getPlan(),
                tenantSubscription.getStartDate(), tenantSubscription.getEndDate(),
                tenantSubscription.getUpdatedBy(), tenantSubscription.getUpdatedAt());
        entity.assignTenant(tenantSubscription.getTenantId());
        return entity;
    }

    public static TenantSubscription toModel(final TenantSubscriptionEntity entity) {
        return new TenantSubscription(entity.getTenantSubscriptionId(), entity.tenantId(), entity.getPlan(),
                entity.getStartDate(), entity.getEndDate(), entity.getUpdatedBy(), entity.getUpdatedAt());
    }
}
