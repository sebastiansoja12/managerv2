package com.warehouse.shipment.domain.vo.conf;

import com.warehouse.commonassets.enumeration.Feature;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public record OperatorShipmentConfiguration(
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

    private static final OperatorShipmentConfiguration DEFAULT = new OperatorShipmentConfiguration(
            ShipmentValidationRules.defaults(),
            ShipmentLabelSettings.defaults(),
            ShipmentLimits.defaults(),
            ShipmentWorkflowSettings.defaults(),
            TrackingNumberRule.defaults(),
            ShipmentNotificationSettings.defaults(),
            false,
            EnumSet.allOf(Feature.class),
            false
    );

    public OperatorShipmentConfiguration {
        validationRules = Objects.requireNonNullElse(validationRules, ShipmentValidationRules.defaults());
        labelSettings = Objects.requireNonNullElse(labelSettings, ShipmentLabelSettings.defaults());
        limits = Objects.requireNonNullElse(limits, ShipmentLimits.defaults());
        workflowSettings = Objects.requireNonNullElse(workflowSettings, ShipmentWorkflowSettings.defaults());
        trackingNumberRule = Objects.requireNonNullElse(trackingNumberRule, TrackingNumberRule.defaults());
        notificationSettings = Objects.requireNonNullElse(notificationSettings, ShipmentNotificationSettings.defaults());
        features = features == null ? Set.copyOf(EnumSet.allOf(Feature.class)) : Set.copyOf(features);
    }

    public OperatorShipmentConfiguration(final ShipmentValidationRules validationRules,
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

    public OperatorShipmentConfiguration(final ShipmentValidationRules validationRules,
                                         final ShipmentLabelSettings labelSettings,
                                         final ShipmentLimits limits,
                                         final ShipmentWorkflowSettings workflowSettings,
                                         final TrackingNumberRule trackingNumberRule,
                                         final ShipmentNotificationSettings notificationSettings,
                                         final boolean paymentsEnabled) {
        this(validationRules, labelSettings, limits, workflowSettings, trackingNumberRule, notificationSettings,
                paymentsEnabled, null);
    }

    public OperatorShipmentConfiguration(final ShipmentValidationRules validationRules,
                                         final ShipmentLabelSettings labelSettings,
                                         final ShipmentLimits limits,
                                         final ShipmentWorkflowSettings workflowSettings,
                                         final TrackingNumberRule trackingNumberRule,
                                         final ShipmentNotificationSettings notificationSettings) {
        this(validationRules, labelSettings, limits, workflowSettings, trackingNumberRule, notificationSettings,
                false);
    }

    public static OperatorShipmentConfiguration defaults() {
        return DEFAULT;
    }
}
