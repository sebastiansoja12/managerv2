package com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;

import java.util.Optional;

public interface OperatorConfigurationCache {

    Optional<OperatorConfiguration> find(final TenantId operatorId);

    void put(final TenantId operatorId, final OperatorConfiguration configuration);

    void evict(final TenantId operatorId);
}
