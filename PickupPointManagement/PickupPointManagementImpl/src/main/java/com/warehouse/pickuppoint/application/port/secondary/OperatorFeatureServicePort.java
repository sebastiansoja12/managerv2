package com.warehouse.pickuppoint.application.port.secondary;

import com.warehouse.commonassets.enumeration.Feature;

import java.util.Set;

public interface OperatorFeatureServicePort {

    Set<Feature> currentFeatures();
}
