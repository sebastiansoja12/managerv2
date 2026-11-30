package com.warehouse.shipment.domain.vo;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.enumeration.ShipmentPriority;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;

import java.util.EnumSet;
import java.util.Set;

public record ShipmentServiceProfile(
        CountryCode senderCountryCode,
        CountryCode recipientCountryCode,
        ShipmentServiceLevel serviceLevel,
        ShipmentPriority priority,
        PickupMethod pickupMethod,
        DeliveryMethod deliveryMethod,
        Money declaredValue
) {

    public Set<Feature> requiredFeatures() {
        final Set<Feature> required = EnumSet.noneOf(Feature.class);
        required.add(isInternational() ? Feature.INTERNATIONAL_SHIPPING : Feature.DOMESTIC_SHIPPING);
        if (serviceLevel == ShipmentServiceLevel.EXPRESS || priority == ShipmentPriority.EXPRESS) {
            required.add(Feature.EXPRESS_SHIPPING);
        }
        if (pickupMethod == PickupMethod.LOCKER || deliveryMethod == DeliveryMethod.LOCKER) {
            required.add(Feature.PARCEL_LOCKERS);
        }
        if (pickupMethod == PickupMethod.PICKUP_POINT || deliveryMethod == DeliveryMethod.PICKUP_POINT) {
            required.add(Feature.PICKUP_POINTS);
        }
        if (deliveryMethod == DeliveryMethod.COURIER) {
            required.add(Feature.HOME_DELIVERY);
        }
        if (declaredValue != null && declaredValue.isPositive()) {
            required.add(Feature.INSURANCE);
        }
        return required;
    }

    private boolean isInternational() {
        return senderCountryCode != null && recipientCountryCode != null
                && senderCountryCode != recipientCountryCode;
    }
}
