package com.warehouse.organisationstructure.api.dto;

import java.math.BigDecimal;

public record ShipmentPaymentConfigurationDto(
        boolean allowCashOnDelivery,
        BigDecimal maxCashOnDeliveryAmount,
        CashOnDeliveryPaymentMethodDto cashOnDeliveryPaymentMethod,
        BigDecimal requireInsuranceAboveValue,
        Integer paymentDeadlineHours,
        Boolean paymentsEnabled,
        String billingStreet,
        String billingPostalCode,
        String billingCity,
        String billingCountryCode,
        String bankAccount
) {

    public ShipmentPaymentConfigurationDto(final boolean allowCashOnDelivery,
                                           final BigDecimal maxCashOnDeliveryAmount,
                                           final CashOnDeliveryPaymentMethodDto cashOnDeliveryPaymentMethod,
                                           final BigDecimal requireInsuranceAboveValue,
                                           final Integer paymentDeadlineHours,
                                           final Boolean paymentsEnabled) {
        this(allowCashOnDelivery, maxCashOnDeliveryAmount, cashOnDeliveryPaymentMethod, requireInsuranceAboveValue,
                paymentDeadlineHours, paymentsEnabled, null, null, null, null, null);
    }
}
