package com.warehouse.pickuppoint.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.pickuppoint.application.port.secondary.OperatorFeatureServicePort;

import java.util.Set;

public class OperatorFeatureServiceAdapter implements OperatorFeatureServicePort {

    private final OperatorConfigurationApiService operatorConfigurationApiService;

    public OperatorFeatureServiceAdapter(final OperatorConfigurationApiService operatorConfigurationApiService) {
        this.operatorConfigurationApiService = operatorConfigurationApiService;
    }

    @Override
    public Set<Feature> currentFeatures() {
        return operatorConfigurationApiService.getCurrentFeatures();
    }
}
