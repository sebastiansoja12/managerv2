package com.warehouse.billing.payment.configuration;

import java.util.Arrays;

public enum PaymentGatewayType {
    FAKE,
    STRIPE;

    public static PaymentGatewayType of(final String value) {
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Property billing.payment-gateway "
                        + "(BILLING_PAYMENT_GATEWAY) must be set to 'stripe' or 'fake', but was '" + value + "'"));
    }
}
