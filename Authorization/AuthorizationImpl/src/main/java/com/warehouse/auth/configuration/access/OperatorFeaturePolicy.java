package com.warehouse.auth.configuration.access;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import org.springframework.stereotype.Component;

@Component("operatorFeaturePolicy")
public class OperatorFeaturePolicy {

    private final OperatorConfigurationApiService operatorConfigurationApiService;

    public OperatorFeaturePolicy(final OperatorConfigurationApiService operatorConfigurationApiService) {
        this.operatorConfigurationApiService = operatorConfigurationApiService;
    }

    public boolean isEnabled(final String feature) {
        return operatorConfigurationApiService.getCurrentFeatures().contains(Feature.valueOf(feature));
    }
}
