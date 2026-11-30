package com.warehouse.shipment.domain.service;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.enumeration.Currency;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.enumeration.ShipmentPriority;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.ShipmentServiceProfile;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ShipmentFeatureValidationServiceTest {

    private final ShipmentFeatureValidationService service = new ShipmentFeatureValidationService();

    @Test
    void shouldAcceptDomesticCourierShipmentWithBasicFeatures() {
        final Result<Void, ErrorCode> result = service.validate(
                profile(CountryCode.PL, ShipmentServiceLevel.STANDARD, DeliveryMethod.COURIER, null),
                EnumSet.of(Feature.DOMESTIC_SHIPPING, Feature.HOME_DELIVERY));

        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    void shouldRejectInternationalShipmentWhenFeatureDisabled() {
        final Result<Void, ErrorCode> result = service.validate(
                profile(CountryCode.DE, ShipmentServiceLevel.STANDARD, DeliveryMethod.COURIER, null),
                EnumSet.of(Feature.DOMESTIC_SHIPPING, Feature.HOME_DELIVERY));

        assertThat(result.getFailure()).isEqualTo(ErrorCode.INTERNATIONAL_SHIPPING_NOT_ENABLED);
    }

    @Test
    void shouldRejectExpressShipmentWhenFeatureDisabled() {
        final Result<Void, ErrorCode> result = service.validate(
                profile(CountryCode.PL, ShipmentServiceLevel.EXPRESS, DeliveryMethod.COURIER, null),
                EnumSet.of(Feature.DOMESTIC_SHIPPING, Feature.HOME_DELIVERY));

        assertThat(result.getFailure()).isEqualTo(ErrorCode.EXPRESS_SHIPPING_NOT_ENABLED);
    }

    @Test
    void shouldRejectLockerDeliveryWhenFeatureDisabled() {
        final Result<Void, ErrorCode> result = service.validate(
                profile(CountryCode.PL, ShipmentServiceLevel.STANDARD, DeliveryMethod.LOCKER, null),
                EnumSet.of(Feature.DOMESTIC_SHIPPING, Feature.PICKUP_POINTS));

        assertThat(result.getFailure()).isEqualTo(ErrorCode.PARCEL_LOCKERS_NOT_ENABLED);
    }

    @Test
    void shouldRejectPickupPointDeliveryWhenFeatureDisabled() {
        final Result<Void, ErrorCode> result = service.validate(
                profile(CountryCode.PL, ShipmentServiceLevel.STANDARD, DeliveryMethod.PICKUP_POINT, null),
                EnumSet.of(Feature.DOMESTIC_SHIPPING, Feature.PARCEL_LOCKERS));

        assertThat(result.getFailure()).isEqualTo(ErrorCode.PICKUP_POINTS_NOT_ENABLED);
    }

    @Test
    void shouldRejectHomeDeliveryWhenFeatureDisabled() {
        final Result<Void, ErrorCode> result = service.validate(
                profile(CountryCode.PL, ShipmentServiceLevel.STANDARD, DeliveryMethod.COURIER, null),
                EnumSet.of(Feature.DOMESTIC_SHIPPING));

        assertThat(result.getFailure()).isEqualTo(ErrorCode.HOME_DELIVERY_NOT_ENABLED);
    }

    @Test
    void shouldRejectDeclaredValueWhenInsuranceDisabled() {
        final Result<Void, ErrorCode> result = service.validate(
                profile(CountryCode.PL, ShipmentServiceLevel.STANDARD, DeliveryMethod.COURIER,
                        Money.from(new BigDecimal("100.00"), Currency.PLN)),
                EnumSet.of(Feature.DOMESTIC_SHIPPING, Feature.HOME_DELIVERY));

        assertThat(result.getFailure()).isEqualTo(ErrorCode.INSURANCE_NOT_ENABLED);
    }

    @Test
    void shouldRequireOnlyRouteFeatureWhenProfileHasNoServiceDetails() {
        final ShipmentServiceProfile route = new ShipmentServiceProfile(CountryCode.PL, CountryCode.PL,
                null, null, null, null, null);

        assertThat(route.requiredFeatures()).containsExactly(Feature.DOMESTIC_SHIPPING);
        assertThat(service.validate(route, Set.of(Feature.DOMESTIC_SHIPPING)).isSuccess()).isTrue();
    }

    private static ShipmentServiceProfile profile(final CountryCode recipientCountry,
                                                  final ShipmentServiceLevel serviceLevel,
                                                  final DeliveryMethod deliveryMethod,
                                                  final Money declaredValue) {
        return new ShipmentServiceProfile(CountryCode.PL, recipientCountry, serviceLevel, ShipmentPriority.MEDIUM,
                PickupMethod.DEPARTMENT, deliveryMethod, declaredValue);
    }
}
