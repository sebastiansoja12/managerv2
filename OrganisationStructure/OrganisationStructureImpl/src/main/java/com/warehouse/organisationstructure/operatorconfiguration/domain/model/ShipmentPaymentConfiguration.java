package com.warehouse.organisationstructure.operatorconfiguration.domain.model;

import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.CashOnDeliveryPaymentMethod;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ShipmentPaymentConfiguration {
    public static final int DEFAULT_PAYMENT_DEADLINE_HOURS = 72;
    public static final int MONEY_SCALE = 2;
    public static final BigDecimal DEFAULT_MAX_CASH_ON_DELIVERY_AMOUNT = new BigDecimal("5000.00");

    private boolean allowCashOnDelivery;
    private BigDecimal maxCashOnDeliveryAmount = money(null);
    private CashOnDeliveryPaymentMethod cashOnDeliveryPaymentMethod;
    private BigDecimal requireInsuranceAboveValue = money(null);
    private int paymentDeadlineHours = DEFAULT_PAYMENT_DEADLINE_HOURS;
    private boolean paymentsEnabled;
    private String billingStreet;
    private String billingPostalCode;
    private String billingCity;
    private String billingCountryCode;
    private String bankAccount;

    public ShipmentPaymentConfiguration() {
    }

    public ShipmentPaymentConfiguration(final boolean allowCashOnDelivery,
                                        final BigDecimal maxCashOnDeliveryAmount,
                                        final CashOnDeliveryPaymentMethod cashOnDeliveryPaymentMethod,
                                        final BigDecimal requireInsuranceAboveValue,
                                        final Integer paymentDeadlineHours,
                                        final Boolean paymentsEnabled) {
        this(allowCashOnDelivery, maxCashOnDeliveryAmount, cashOnDeliveryPaymentMethod, requireInsuranceAboveValue,
                paymentDeadlineHours, paymentsEnabled, null, null, null, null, null);
    }

    public ShipmentPaymentConfiguration(final boolean allowCashOnDelivery,
                                        final BigDecimal maxCashOnDeliveryAmount,
                                        final CashOnDeliveryPaymentMethod cashOnDeliveryPaymentMethod,
                                        final BigDecimal requireInsuranceAboveValue,
                                        final Integer paymentDeadlineHours,
                                        final Boolean paymentsEnabled,
                                        final String billingStreet,
                                        final String billingPostalCode,
                                        final String billingCity,
                                        final String billingCountryCode,
                                        final String bankAccount) {
        this.allowCashOnDelivery = allowCashOnDelivery;
        this.maxCashOnDeliveryAmount = money(maxCashOnDeliveryAmount);
        this.cashOnDeliveryPaymentMethod = cashOnDeliveryPaymentMethod;
        this.requireInsuranceAboveValue = money(requireInsuranceAboveValue);
        this.paymentDeadlineHours = paymentDeadlineHours != null ? paymentDeadlineHours
                : DEFAULT_PAYMENT_DEADLINE_HOURS;
        this.paymentsEnabled = Boolean.TRUE.equals(paymentsEnabled);
        this.billingStreet = billingStreet;
        this.billingPostalCode = billingPostalCode;
        this.billingCity = billingCity;
        this.billingCountryCode = billingCountryCode;
        this.bankAccount = bankAccount;
    }

    public static ShipmentPaymentConfiguration defaultConfiguration() {
        return new ShipmentPaymentConfiguration(true, DEFAULT_MAX_CASH_ON_DELIVERY_AMOUNT, CashOnDeliveryPaymentMethod.BOTH,
                BigDecimal.ZERO,
                DEFAULT_PAYMENT_DEADLINE_HOURS, false);
    }

    public ShipmentPaymentConfiguration withPaymentsEnabled(final boolean enabled) {
        return new ShipmentPaymentConfiguration(allowCashOnDelivery, maxCashOnDeliveryAmount,
                cashOnDeliveryPaymentMethod, requireInsuranceAboveValue, paymentDeadlineHours, enabled, billingStreet,
                billingPostalCode, billingCity, billingCountryCode, bankAccount);
    }

    public boolean isAllowCashOnDelivery() { return allowCashOnDelivery; }
    public BigDecimal getMaxCashOnDeliveryAmount() { return maxCashOnDeliveryAmount; }
    public CashOnDeliveryPaymentMethod getCashOnDeliveryPaymentMethod() { return cashOnDeliveryPaymentMethod; }
    public BigDecimal getRequireInsuranceAboveValue() { return requireInsuranceAboveValue; }
    public int getPaymentDeadlineHours() { return paymentDeadlineHours; }
    public boolean isPaymentsEnabled() { return paymentsEnabled; }
    public String getBillingStreet() { return billingStreet; }
    public String getBillingPostalCode() { return billingPostalCode; }
    public String getBillingCity() { return billingCity; }
    public String getBillingCountryCode() { return billingCountryCode; }
    public String getBankAccount() { return bankAccount; }

    /**
     * Money is always kept with two decimal places, so 5000, 5000.0 and 5000.00 are the same value
     * in memory, in the database (NUMERIC(19,2)) and in equals().
     */
    static BigDecimal money(final BigDecimal amount) {
        return (amount != null ? amount : BigDecimal.ZERO).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
