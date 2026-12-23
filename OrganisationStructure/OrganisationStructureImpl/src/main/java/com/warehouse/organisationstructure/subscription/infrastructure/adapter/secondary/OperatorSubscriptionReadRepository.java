package com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TenantSubscriptionId;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.entity.OperatorSubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OperatorSubscriptionReadRepository
        extends JpaRepository<OperatorSubscriptionEntity, TenantSubscriptionId> {

    Optional<OperatorSubscriptionEntity> findByOperatorId(final TenantId operatorId);
}
