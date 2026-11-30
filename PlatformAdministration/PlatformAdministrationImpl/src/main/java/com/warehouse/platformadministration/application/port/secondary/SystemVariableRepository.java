package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.eventoutbox.system.SystemVariableKey;
import com.warehouse.platformadministration.domain.model.SystemVariable;

import java.util.List;
import java.util.Optional;

public interface SystemVariableRepository {

    List<SystemVariable> findAll();

    Optional<SystemVariable> find(final SystemVariableKey key);

    SystemVariable save(final SystemVariable systemVariable);
}
