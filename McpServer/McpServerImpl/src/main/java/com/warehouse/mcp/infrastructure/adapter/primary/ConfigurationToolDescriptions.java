package com.warehouse.mcp.infrastructure.adapter.primary;

final class ConfigurationToolDescriptions {

    /** Remove a setting from here in the same change that makes the system enforce it. */
    static final String NOT_ENFORCED_SETTINGS = " These settings are stored but have no effect yet, tell the user "
            + "when they ask about them: all of FLEET, SORTING and PICKUP_POINTS; COMMUNICATION except "
            + "defaultCustomerLanguage; REGIONAL except timeZone; in SHIPMENT the sections returnConfiguration, "
            + "slaConfiguration, dataRetentionConfiguration and the fields autoGenerateLabels, includeReturnLabel, "
            + "attachPackingSlip, autoAssignCourier, autoCloseDelivered, pickupCutoffTime, notifySenderOnException, "
            + "redirectToPickupPointAfterFailure, allowCashOnDelivery, maxCashOnDeliveryAmount, "
            + "cashOnDeliveryPaymentMethod, requireInsuranceAboveValue.";

    private ConfigurationToolDescriptions() {
    }
}
