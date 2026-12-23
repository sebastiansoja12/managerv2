package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.enumeration.Feature;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.LabelFormat;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.TrackingNumberDateFormat;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.TrackingNumberPrefixMode;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.entity.TenantConfigurationEntity;

class TenantConfigurationMapperTest {

    @Test
    void shouldMapConfigurationToEntityAndBack() {
        final TenantConfigurationEntity entity = TenantConfigurationMapper.toEntity(
                TenantTestFixtures.TENANT_ID,
                TenantTestFixtures.configuration()
        );

        final TenantConfiguration configuration = TenantConfigurationMapper.toModel(entity);

        assertNotNull(configuration);
        assertTrue(configuration.isEnabled(Feature.INTERNATIONAL_SHIPPING));
        assertTrue(configuration.isEnabled(Feature.INSURANCE));
        assertEquals(31.5, configuration.getShipmentLimits().getMaxWeight());
        assertFalse(configuration.getShipmentLimits().isAllowOversized());
        assertTrue(configuration.getShipmentConfiguration().getValidationConfiguration().isValidateAddressData());
        assertEquals(LabelFormat.PDF_A6,
                configuration.getShipmentConfiguration().getLabelConfiguration().getLabelFormat());
        assertEquals(TrackingNumberPrefixMode.CUSTOM,
                configuration.getShipmentConfiguration().getTrackingNumberRule().getPrefixMode());
        assertEquals(7, configuration.getDeliveryTimeConfiguration().getInternationalDeliveryDays());
    }

    @Test
    void shouldFallbackToDefaultConfigurationWhenSourceIsNull() {
        final TenantConfigurationEntity entity = TenantConfigurationMapper.toEntity(
                TenantTestFixtures.TENANT_ID,
                null
        );

        final TenantConfiguration configuration = TenantConfigurationMapper.toModel(entity);

        assertTrue(configuration.isEnabled(Feature.DOMESTIC_SHIPPING));
        assertFalse(configuration.isEnabled(Feature.INTERNATIONAL_SHIPPING));
        assertFalse(configuration.isEnabled(Feature.CASH_ON_DELIVERY));
        assertEquals(TrackingNumberDateFormat.YYYYMMDD,
                configuration.getShipmentConfiguration().getTrackingNumberRule().getDateFormat());
    }

    @Test
    void shouldReturnNullForNullEntity() {
        assertNull(TenantConfigurationMapper.toModel(null));
    }
}
