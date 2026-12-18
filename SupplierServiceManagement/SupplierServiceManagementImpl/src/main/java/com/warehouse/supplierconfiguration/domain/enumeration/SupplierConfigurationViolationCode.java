package com.warehouse.supplierconfiguration.domain.enumeration;

public enum SupplierConfigurationViolationCode {
    REQUIRED,
    MUST_BE_POSITIVE,
    SUBSTITUTE_SELF,
    SUBSTITUTE_UNAVAILABLE,
    ENFORCED_BY_POLICY,
    RELAXES_OPERATOR_REQUIREMENT,
    EXCEEDS_OPERATOR_LIMIT
}
