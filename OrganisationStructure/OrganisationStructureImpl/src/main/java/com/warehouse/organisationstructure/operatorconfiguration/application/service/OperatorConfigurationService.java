package com.warehouse.organisationstructure.operatorconfiguration.application.service;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;

import java.util.Optional;

public interface OperatorConfigurationService {

    Optional<OperatorConfiguration> getByOperatorId(final TenantId operatorId);

    OperatorConfiguration create(final TenantId operatorId, final OperatorConfiguration configuration);
}
