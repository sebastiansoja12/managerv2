package com.warehouse.supplierconfiguration.domain.enumeration;

public enum SupplierConfigurationViolationCode {
    REQUIRED,
    MUST_BE_POSITIVE,
    SUBSTITUTE_SELF,
    SUBSTITUTE_UNAVAILABLE,
    ENFORCED_BY_POLICY,
    RELAXES_TENANT_REQUIREMENT,
    EXCEEDS_TENANT_LIMIT
}
