package com.warehouse.platformadministration.domain.exception;

import com.warehouse.eventoutbox.system.SystemVariableKey;

public class SystemVariableNotFoundException extends RuntimeException {

    public SystemVariableNotFoundException(final SystemVariableKey key) {
        super("Unknown system variable: " + key.value());
    }
}
