package com.warehouse.platformadministration.domain.model;

import com.warehouse.eventoutbox.system.SystemVariableDefinition;
import com.warehouse.eventoutbox.system.SystemVariableKey;
import com.warehouse.platformadministration.domain.exception.SystemVariableNotFoundException;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Every system variable declared by the modules of this application ({@code SystemVariableDefinition} beans). */
public record SystemVariableCatalog(List<SystemVariableDefinition<?>> definitions) {

    public SystemVariableCatalog {
        definitions = definitions.stream()
                .sorted(Comparator.comparing(definition -> definition.key().value()))
                .toList();
        final Set<SystemVariableKey> keys = new HashSet<>();
        definitions.forEach(definition -> {
            if (!keys.add(definition.key())) {
                throw new IllegalStateException("System variable " + definition.key().value() + " is declared twice");
            }
        });
    }

    public boolean defines(final SystemVariableKey key) {
        return definitions.stream().anyMatch(definition -> definition.key().equals(key));
    }

    public SystemVariableDefinition<?> definitionOf(final SystemVariableKey key) {
        return definitions.stream()
                .filter(definition -> definition.key().equals(key))
                .findFirst()
                .orElseThrow(() -> new SystemVariableNotFoundException(key));
    }
}
