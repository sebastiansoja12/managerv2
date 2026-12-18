package com.warehouse.supplierconfiguration.domain.vo;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.supplierconfiguration.domain.enumeration.LabelFormat;
import com.warehouse.supplierconfiguration.domain.enumeration.ShipmentSortOrder;
import com.warehouse.commonassets.enumeration.SupplierSetting;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public record SupplierConfigurationValues(Map<SupplierSetting, Boolean> settings,
                                          Integer maxDeliveryAttempts,
                                          Integer maxShipmentsPerRoute,
                                          SupplierId substituteSupplierId,
                                          LabelFormat preferredLabelFormat,
                                          ShipmentSortOrder defaultShipmentSortOrder) {

    public static final int DEFAULT_MAX_DELIVERY_ATTEMPTS = 3;

    private static final Set<SupplierSetting> INHERITED_SETTINGS = Set.of(SupplierSetting.AUTO_GENERATE_LABELS);

    public SupplierConfigurationValues {
        final EnumMap<SupplierSetting, Boolean> copiedSettings = new EnumMap<>(SupplierSetting.class);
        copiedSettings.putAll(settings);
        settings = Collections.unmodifiableMap(copiedSettings);
    }

    public static SupplierConfigurationValues defaults() {
        final EnumMap<SupplierSetting, Boolean> defaultSettings = new EnumMap<>(SupplierSetting.class);
        Arrays.stream(SupplierSetting.values())
                .forEach(setting -> defaultSettings.put(setting, setting.getDefaultValue()));
        return new SupplierConfigurationValues(defaultSettings, DEFAULT_MAX_DELIVERY_ATTEMPTS, null, null,
                LabelFormat.PDF_A6, ShipmentSortOrder.DELIVERY_ORDER);
    }

    public static SupplierConfigurationValues courierDefaults() {
        final SupplierConfigurationValues defaults = defaults();
        final EnumMap<SupplierSetting, Boolean> ownSettings = new EnumMap<>(SupplierSetting.class);
        ownSettings.putAll(defaults.settings());
        ownSettings.keySet().removeAll(INHERITED_SETTINGS);
        return new SupplierConfigurationValues(ownSettings, defaults.maxDeliveryAttempts(),
                defaults.maxShipmentsPerRoute(), defaults.substituteSupplierId(), defaults.preferredLabelFormat(),
                defaults.defaultShipmentSortOrder());
    }

    public boolean isEnabled(final SupplierSetting setting) {
        return Boolean.TRUE.equals(settings.get(setting));
    }

    public SupplierConfigurationValues withSubstitute(final SupplierId substituteSupplierId) {
        return new SupplierConfigurationValues(settings, maxDeliveryAttempts, maxShipmentsPerRoute,
                substituteSupplierId, preferredLabelFormat, defaultShipmentSortOrder);
    }

    public SupplierConfigurationValues withMaxDeliveryAttempts(final Integer changedMaxDeliveryAttempts) {
        return new SupplierConfigurationValues(settings, changedMaxDeliveryAttempts, maxShipmentsPerRoute,
                substituteSupplierId, preferredLabelFormat, defaultShipmentSortOrder);
    }

    public SupplierConfigurationValues withChanges(final SupplierConfigurationValues visibleValues,
                                                   final SupplierConfigurationValues requestedValues) {
        final EnumMap<SupplierSetting, Boolean> chosenSettings = new EnumMap<>(SupplierSetting.class);
        chosenSettings.putAll(settings);
        requestedValues.settings().entrySet()
                .stream()
                .filter(entry -> !Objects.equals(visibleValues.settings().get(entry.getKey()), entry.getValue()))
                .forEach(entry -> chosenSettings.put(entry.getKey(), entry.getValue()));
        final Integer chosenDeliveryAttempts = Objects.equals(visibleValues.maxDeliveryAttempts(),
                requestedValues.maxDeliveryAttempts()) ? maxDeliveryAttempts : requestedValues.maxDeliveryAttempts();
        return new SupplierConfigurationValues(chosenSettings, chosenDeliveryAttempts,
                requestedValues.maxShipmentsPerRoute(), requestedValues.substituteSupplierId(),
                requestedValues.preferredLabelFormat(), requestedValues.defaultShipmentSortOrder());
    }

    public SupplierConfigurationValues withSettings(final Map<SupplierSetting, Boolean> changedSettings) {
        final EnumMap<SupplierSetting, Boolean> mergedSettings = new EnumMap<>(SupplierSetting.class);
        mergedSettings.putAll(settings);
        mergedSettings.putAll(changedSettings);
        return new SupplierConfigurationValues(mergedSettings, maxDeliveryAttempts, maxShipmentsPerRoute,
                substituteSupplierId, preferredLabelFormat, defaultShipmentSortOrder);
    }
}
