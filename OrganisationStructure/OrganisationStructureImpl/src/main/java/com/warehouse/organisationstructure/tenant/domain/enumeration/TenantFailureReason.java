package com.warehouse.organisationstructure.tenant.domain.enumeration;

public enum TenantFailureReason implements EnumValue {
    TAX_ID_REQUIRED("Tax id is required to update tenant"),
    COMPANY_NAME_REQUIRED("Company name is required to update tenant"),
    STATUS_REQUIRED("Tenant status must not be null");

    private final String message;

    TenantFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
