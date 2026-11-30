package com.warehouse.shipment.domain.service;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.ShipmentServiceProfile;

import java.util.Set;

public class ShipmentFeatureValidationService {

    public Result<Void, ErrorCode> validate(final ShipmentServiceProfile profile, final Set<Feature> enabledFeatures) {
        return profile.requiredFeatures().stream()
                .filter(feature -> !enabledFeatures.contains(feature))
                .findFirst()
                .map(feature -> Result.<Void, ErrorCode>failure(errorCodeFor(feature)))
                .orElseGet(Result::success);
    }

    ErrorCode errorCodeFor(final Feature feature) {
        return switch (feature) {
            case DOMESTIC_SHIPPING -> ErrorCode.DOMESTIC_SHIPPING_NOT_ENABLED;
            case INTERNATIONAL_SHIPPING -> ErrorCode.INTERNATIONAL_SHIPPING_NOT_ENABLED;
            case EXPRESS_SHIPPING -> ErrorCode.EXPRESS_SHIPPING_NOT_ENABLED;
            case PARCEL_LOCKERS -> ErrorCode.PARCEL_LOCKERS_NOT_ENABLED;
            case PICKUP_POINTS -> ErrorCode.PICKUP_POINTS_NOT_ENABLED;
            case HOME_DELIVERY -> ErrorCode.HOME_DELIVERY_NOT_ENABLED;
            case INSURANCE -> ErrorCode.INSURANCE_NOT_ENABLED;
            default -> throw new IllegalArgumentException("Feature is not validated on shipment creation: " + feature);
        };
    }
}
