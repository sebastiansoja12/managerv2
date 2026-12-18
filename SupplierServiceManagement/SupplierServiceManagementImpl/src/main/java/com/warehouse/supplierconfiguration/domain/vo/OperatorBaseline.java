package com.warehouse.supplierconfiguration.domain.vo;

import com.warehouse.commonassets.enumeration.SupplierSetting;

import java.util.Map;
import java.util.Set;

public record OperatorBaseline(Set<SupplierSetting> requiredSettings,
                               Map<SupplierSetting, Boolean> preferenceDefaults,
                               Integer maxDeliveryAttempts) {

    public OperatorBaseline {
        requiredSettings = Set.copyOf(requiredSettings);
        preferenceDefaults = Map.copyOf(preferenceDefaults);
    }

    public static OperatorBaseline none() {
        return new OperatorBaseline(Set.of(), Map.of(), null);
    }

    public boolean requires(final SupplierSetting setting) {
        return requiredSettings.contains(setting);
    }

    public boolean isExceededBy(final Integer deliveryAttempts) {
        return maxDeliveryAttempts != null && deliveryAttempts != null && deliveryAttempts > maxDeliveryAttempts;
    }

    public Integer limitDeliveryAttempts(final Integer deliveryAttempts) {
        return isExceededBy(deliveryAttempts) ? maxDeliveryAttempts : deliveryAttempts;
    }
}
