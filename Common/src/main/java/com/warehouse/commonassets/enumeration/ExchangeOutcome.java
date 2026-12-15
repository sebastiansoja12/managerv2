package com.warehouse.commonassets.enumeration;

public enum ExchangeOutcome {
    SUCCESS,
    FAILURE;

    public static ExchangeOutcome of(final String faultDescription) {
        return faultDescription == null ? SUCCESS : FAILURE;
    }
}
