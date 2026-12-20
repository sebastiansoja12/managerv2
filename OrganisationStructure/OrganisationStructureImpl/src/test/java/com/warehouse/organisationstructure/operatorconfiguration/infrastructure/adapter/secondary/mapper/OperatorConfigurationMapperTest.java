package com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.enumeration.Feature;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.warehouse.organisationstructure.OperatorTestFixtures;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.LabelFormat;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.TrackingNumberDateFormat;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.TrackingNumberPrefixMode;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.entity.OperatorConfigurationEntity;

class OperatorConfigurationMapperTest {

    @Test
    void shouldMapConfigurationToEntityAndBack() {
        final OperatorConfigurationEntity entity = OperatorConfigurationMapper.toEntity(
                OperatorTestFixtures.OPERATOR_ID,
                OperatorTestFixtures.configuration()
        );

        final OperatorConfiguration configuration = OperatorConfigurationMapper.toModel(entity);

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
        final OperatorConfigurationEntity entity = OperatorConfigurationMapper.toEntity(
                OperatorTestFixtures.OPERATOR_ID,
                null
        );

        final OperatorConfiguration configuration = OperatorConfigurationMapper.toModel(entity);

        assertTrue(configuration.isEnabled(Feature.DOMESTIC_SHIPPING));
        assertFalse(configuration.isEnabled(Feature.INTERNATIONAL_SHIPPING));
        assertFalse(configuration.isEnabled(Feature.CASH_ON_DELIVERY));
        assertEquals(TrackingNumberDateFormat.YYYYMMDD,
                configuration.getShipmentConfiguration().getTrackingNumberRule().getDateFormat());
    }

    @Test
    void shouldReturnNullForNullEntity() {
        assertNull(OperatorConfigurationMapper.toModel(null));
    }
}
