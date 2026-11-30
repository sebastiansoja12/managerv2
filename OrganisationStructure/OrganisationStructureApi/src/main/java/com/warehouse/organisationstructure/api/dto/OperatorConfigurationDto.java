package com.warehouse.organisationstructure.api.dto;

import com.warehouse.commonassets.enumeration.Feature;
import java.util.Set;

public record OperatorConfigurationDto(
        Set<Feature> features,
        ShipmentConfigurationDto shipmentConfiguration,
        DeliveryTimeConfigurationDto deliveryTimeConfiguration
) {
}
