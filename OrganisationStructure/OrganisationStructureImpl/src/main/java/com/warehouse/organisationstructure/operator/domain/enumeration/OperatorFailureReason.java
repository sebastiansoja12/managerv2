package com.warehouse.organisationstructure.operator.domain.enumeration;

public enum OperatorFailureReason implements EnumValue {
    TAX_ID_REQUIRED("Tax id is required to update operator"),
    COMPANY_NAME_REQUIRED("Company name is required to update operator"),
    STATUS_REQUIRED("Operator status must not be null");

    private final String message;

    OperatorFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
