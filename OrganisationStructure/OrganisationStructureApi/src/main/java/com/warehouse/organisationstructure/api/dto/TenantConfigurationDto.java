package com.warehouse.organisationstructure.api.dto;

import com.warehouse.commonassets.enumeration.Feature;
import java.util.Set;

public record TenantConfigurationDto(
        Set<Feature> features,
        ShipmentConfigurationDto shipmentConfiguration,
        DeliveryTimeConfigurationDto deliveryTimeConfiguration
) {
}
