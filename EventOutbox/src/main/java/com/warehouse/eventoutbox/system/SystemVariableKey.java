package com.warehouse.eventoutbox.system;

import java.io.Serializable;

import jakarta.persistence.Embeddable;

@Embeddable
public record SystemVariableKey(String value) implements Serializable {

    public SystemVariableKey {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("System variable key cannot be blank");
        }
    }
}
