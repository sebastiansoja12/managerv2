package com.warehouse.organisationstructure.tenantconfiguration.domain.vo;

import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.LabelFormat;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.NotificationChannel;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.TrackingNumberSource;

import com.warehouse.commonassets.enumeration.Feature;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.warehouse.organisationstructure.TenantTestFixtures;

class TenantConfigurationTest {

    @Test
    void shouldBuildDefaultConfigurationFromTenantFlags() {
        final TenantConfiguration configuration = TenantConfiguration.defaultFor(true, false, true);

        final TenantConfiguration capabilities = configuration;

        assertTrue(capabilities.isEnabled(Feature.DOMESTIC_SHIPPING));
        assertTrue(capabilities.isEnabled(Feature.INTERNATIONAL_SHIPPING));
        assertFalse(capabilities.isEnabled(Feature.CASH_ON_DELIVERY));
        assertTrue(capabilities.isEnabled(Feature.PARCEL_LOCKERS));
        assertTrue(capabilities.isEnabled(Feature.HOME_DELIVERY));
        assertTrue(capabilities.isEnabled(Feature.TRACKING));
        assertNotNull(configuration.getShipmentConfiguration());
        assertTrue(configuration.getShipmentConfiguration().getValidationConfiguration().isValidateAddressData());
        assertEquals(LabelFormat.PDF_A6,
                configuration.getShipmentConfiguration().getLabelConfiguration().getLabelFormat());
        assertNotNull(configuration.getShipmentLimits());
        assertNotNull(configuration.getDeliveryTimeConfiguration());
    }

    @Test
    void shouldKeepExplicitLimitsAndDeliveryTimes() {
        final TenantConfiguration configuration = TenantTestFixtures.configuration();

        assertEquals(31.5, configuration.getShipmentLimits().getMaxWeight());
        assertEquals(0.2, configuration.getShipmentLimits().getMinWeight());
        assertEquals(120.0, configuration.getShipmentLimits().getMaxLength());
        assertEquals(TrackingNumberSource.SEQUENCE,
                configuration.getShipmentConfiguration().getTrackingNumberRule().getSource());
        assertEquals(NotificationChannel.SMS,
                configuration.getShipmentConfiguration().getNotificationConfiguration().getNotificationChannel());
        assertEquals(4, configuration.getDeliveryTimeConfiguration().getMaxDeliveryDays());
        assertEquals(8, configuration.getDeliveryTimeConfiguration().getSameDayDeliveryHours());
    }
}
