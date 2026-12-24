package com.warehouse.shipment.domain.vo.conf;

import com.warehouse.commonassets.enumeration.Feature;

import java.util.Objects;
import java.util.Set;

public record TenantShipmentConfiguration(
        ShipmentValidationRules validationRules,
        ShipmentLabelSettings labelSettings,
        ShipmentLimits limits,
        ShipmentWorkflowSettings workflowSettings,
        TrackingNumberRule trackingNumberRule,
        ShipmentNotificationSettings notificationSettings,
        boolean paymentsEnabled,
        Set<Feature> features,
        boolean handoverTokenRequired
) {

    private static final TenantShipmentConfiguration DEFAULT = new TenantShipmentConfiguration(
            ShipmentValidationRules.defaults(),
            ShipmentLabelSettings.defaults(),
            ShipmentLimits.defaults(),
            ShipmentWorkflowSettings.defaults(),
            TrackingNumberRule.defaults(),
            ShipmentNotificationSettings.defaults(),
            false,
            Set.of(),
            false
    );

    public TenantShipmentConfiguration {
        validationRules = Objects.requireNonNullElse(validationRules, ShipmentValidationRules.defaults());
        labelSettings = Objects.requireNonNullElse(labelSettings, ShipmentLabelSettings.defaults());
        limits = Objects.requireNonNullElse(limits, ShipmentLimits.defaults());
        workflowSettings = Objects.requireNonNullElse(workflowSettings, ShipmentWorkflowSettings.defaults());
        trackingNumberRule = Objects.requireNonNullElse(trackingNumberRule, TrackingNumberRule.defaults());
        notificationSettings = Objects.requireNonNullElse(notificationSettings, ShipmentNotificationSettings.defaults());
        features = features == null ? Set.of() : Set.copyOf(features);
    }

    public TenantShipmentConfiguration(final ShipmentValidationRules validationRules,
                                         final ShipmentLabelSettings labelSettings,
                                         final ShipmentLimits limits,
                                         final ShipmentWorkflowSettings workflowSettings,
                                         final TrackingNumberRule trackingNumberRule,
                                         final ShipmentNotificationSettings notificationSettings,
                                         final boolean paymentsEnabled,
                                         final Set<Feature> features) {
        this(validationRules, labelSettings, limits, workflowSettings, trackingNumberRule, notificationSettings,
                paymentsEnabled, features, false);
    }

    public TenantShipmentConfiguration(final ShipmentValidationRules validationRules,
                                         final ShipmentLabelSettings labelSettings,
                                         final ShipmentLimits limits,
                                         final ShipmentWorkflowSettings workflowSettings,
                                         final TrackingNumberRule trackingNumberRule,
                                         final ShipmentNotificationSettings notificationSettings,
                                         final boolean paymentsEnabled) {
        this(validationRules, labelSettings, limits, workflowSettings, trackingNumberRule, notificationSettings,
                paymentsEnabled, null);
    }

    public TenantShipmentConfiguration(final ShipmentValidationRules validationRules,
                                         final ShipmentLabelSettings labelSettings,
                                         final ShipmentLimits limits,
                                         final ShipmentWorkflowSettings workflowSettings,
                                         final TrackingNumberRule trackingNumberRule,
                                         final ShipmentNotificationSettings notificationSettings) {
        this(validationRules, labelSettings, limits, workflowSettings, trackingNumberRule, notificationSettings,
                false);
    }

    public static TenantShipmentConfiguration defaults() {
        return DEFAULT;
    }
}
