package com.warehouse.organisationstructure.operatorconfiguration.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;

import java.util.Optional;

public interface OperatorConfigurationRepository {

    Optional<OperatorConfiguration> findByOperatorId(final TenantId operatorId);

    OperatorConfiguration save(final TenantId operatorId, final OperatorConfiguration configuration);
}
