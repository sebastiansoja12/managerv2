package com.warehouse.organisationstructure.operator.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;

public interface OperatorConfigurationServicePort {

    Optional<OperatorConfiguration> findByOperatorId(final OperatorId operatorId);

    void save(final OperatorId operatorId, final OperatorConfiguration configuration);
}
