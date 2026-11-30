package com.warehouse.platformadministration.domain.vo;

import com.warehouse.eventoutbox.system.SystemVariableDefinition;
import com.warehouse.platformadministration.domain.model.SystemVariable;

import java.util.Optional;

public record SystemVariableView(SystemVariableDefinition<?> definition, Optional<SystemVariable> stored) {

    public String value() {
        return stored.map(SystemVariable::value).orElse(definition.defaultText());
    }
}
