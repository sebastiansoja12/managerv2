package com.warehouse.supplierconfiguration.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.organisationstructure.api.dto.ProofOfDeliveryModeDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentDeliveryConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLabelConfigurationDto;
import com.warehouse.supplierconfiguration.domain.vo.OperatorBaseline;

import java.util.Map;
import java.util.Set;

public final class OperatorBaselineMapper {

    private OperatorBaselineMapper() {
    }

    public static OperatorBaseline map(final ShipmentConfigurationDto configuration) {
        if (configuration == null) {
            return OperatorBaseline.none();
        }
        return new OperatorBaseline(
                requiredSettings(configuration.deliveryConfiguration()),
                preferenceDefaults(configuration.labelConfiguration()),
                maxDeliveryAttempts(configuration.deliveryConfiguration()));
    }

    private static Set<SupplierSetting> requiredSettings(final ShipmentDeliveryConfigurationDto delivery) {
        if (delivery == null || delivery.proofOfDelivery() == null) {
            return Set.of();
        }
        return requiredSettings(delivery.proofOfDelivery());
    }

    private static Set<SupplierSetting> requiredSettings(final ProofOfDeliveryModeDto proofOfDelivery) {
        return switch (proofOfDelivery) {
            case NONE -> Set.of();
            case SIGNATURE -> Set.of(SupplierSetting.REQUIRE_PROOF_OF_DELIVERY, SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE);
            case PHOTO -> Set.of(SupplierSetting.REQUIRE_PROOF_OF_DELIVERY, SupplierSetting.REQUIRE_DELIVERY_PHOTO);
            case SIGNATURE_AND_PHOTO -> Set.of(SupplierSetting.REQUIRE_PROOF_OF_DELIVERY,
                    SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE,
                    SupplierSetting.REQUIRE_DELIVERY_PHOTO);
        };
    }

    private static Map<SupplierSetting, Boolean> preferenceDefaults(final ShipmentLabelConfigurationDto label) {
        if (label == null) {
            return Map.of();
        }
        return Map.of(SupplierSetting.AUTO_GENERATE_LABELS, label.autoGenerateLabels());
    }

    private static Integer maxDeliveryAttempts(final ShipmentDeliveryConfigurationDto delivery) {
        if (delivery == null || delivery.maxDeliveryAttempts() <= 0) {
            return null;
        }
        return delivery.maxDeliveryAttempts();
    }
}
