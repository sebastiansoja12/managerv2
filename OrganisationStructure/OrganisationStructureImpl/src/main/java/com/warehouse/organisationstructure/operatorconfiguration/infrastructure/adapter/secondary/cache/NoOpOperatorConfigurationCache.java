package com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;

import java.util.Optional;

public class NoOpOperatorConfigurationCache implements OperatorConfigurationCache {

    @Override
    public Optional<OperatorConfiguration> find(final TenantId operatorId) {
        return Optional.empty();
    }

    @Override
    public void put(final TenantId operatorId, final OperatorConfiguration configuration) {
    }

    @Override
    public void evict(final TenantId operatorId) {
    }
}
