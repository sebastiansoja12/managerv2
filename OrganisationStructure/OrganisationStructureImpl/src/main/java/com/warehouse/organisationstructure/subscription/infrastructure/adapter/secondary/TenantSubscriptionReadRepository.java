package com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TenantSubscriptionId;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.entity.TenantSubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TenantSubscriptionReadRepository
        extends JpaRepository<TenantSubscriptionEntity, TenantSubscriptionId> {

    Optional<TenantSubscriptionEntity> findByTenantId(final TenantId tenantId);
}
