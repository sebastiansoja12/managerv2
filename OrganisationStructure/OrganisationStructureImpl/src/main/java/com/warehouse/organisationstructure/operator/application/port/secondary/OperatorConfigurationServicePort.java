package com.warehouse.organisationstructure.operator.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;

public interface OperatorConfigurationServicePort {

    Optional<OperatorConfiguration> findByOperatorId(final TenantId operatorId);

    void save(final TenantId operatorId, final OperatorConfiguration configuration);
}
