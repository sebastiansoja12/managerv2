package com.warehouse.organisationstructure.operator.application.port.secondary;

import java.time.Instant;

import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;

public interface OperatorConfigurationEventServicePort {

    void publishOperatorCreated(final OperatorSnapshot snapshot, final OperatorConfiguration configuration,
                                final Instant timestamp);
}
