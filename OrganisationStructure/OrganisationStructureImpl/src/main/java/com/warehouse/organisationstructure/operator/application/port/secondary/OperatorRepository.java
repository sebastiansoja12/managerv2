package com.warehouse.organisationstructure.operator.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.operator.domain.model.Operator;

import java.util.List;
import java.util.Optional;

public interface OperatorRepository {
    List<Operator> findAll();
    Optional<Operator> findById(final TenantId operatorId);
    Optional<Long> findMaxOperatorIdValue();
    boolean existsById(final TenantId operatorId);
    void save(final Operator operator);
}
