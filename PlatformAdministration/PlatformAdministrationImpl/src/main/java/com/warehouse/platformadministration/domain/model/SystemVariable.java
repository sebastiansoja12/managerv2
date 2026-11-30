package com.warehouse.platformadministration.domain.model;

import com.warehouse.eventoutbox.system.SystemVariableKey;

import java.time.Instant;

public record SystemVariable(SystemVariableKey key, String value, String updatedBy, Instant updatedAt) {
}
