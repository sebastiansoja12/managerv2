package com.warehouse.platformadministration.infrastructure.adapter.primary.api;

import java.time.Instant;
import java.util.List;

public record SystemVariableResponse(String key,
                                     String type,
                                     String description,
                                     String value,
                                     String defaultValue,
                                     List<String> allowedValues,
                                     boolean overridden,
                                     String updatedBy,
                                     Instant updatedAt) {
}
