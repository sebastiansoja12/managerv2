package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import com.warehouse.organisationstructure.tenant.application.port.primary.result.TenantView;
import com.warehouse.commonassets.enumeration.Feature;
import java.math.BigDecimal;

import com.warehouse.organisationstructure.api.dto.CourierAssignmentDateFieldDto;
import com.warehouse.organisationstructure.api.dto.CourierAssignmentWindowTypeDto;
import com.warehouse.organisationstructure.api.dto.DepartmentCourierAssignmentPolicyDto;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.api.dto.DeliveryAreaModeDto;
import com.warehouse.organisationstructure.api.dto.DepartmentCapacityPolicyDto;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.DepartmentConnectionPolicyDto;
import com.warehouse.organisationstructure.api.dto.DepartmentDeliveryAreaPolicyDto;
import com.warehouse.organisationstructure.api.dto.DepartmentLifecyclePolicyDto;
import com.warehouse.organisationstructure.api.dto.DepartmentWorkTransferModeDto;
import com.warehouse.organisationstructure.api.dto.TenantDto;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import com.warehouse.organisationstructure.api.dto.TenantStatusDto;
import com.warehouse.organisationstructure.api.dto.DefaultPickupPointTypeDto;
import com.warehouse.organisationstructure.api.dto.PickupPointConfigurationDto;
import com.warehouse.organisationstructure.api.dto.RecipientVerificationMethodDto;
import com.warehouse.organisationstructure.api.dto.UncoveredPostalCodePolicyDto;
import com.warehouse.organisationstructure.api.dto.CashOnDeliveryPaymentMethodDto;
import com.warehouse.organisationstructure.api.dto.ShipmentPaymentConfigurationDto;
import com.warehouse.organisationstructure.tenantconfiguration.domain.exception.InvalidTenantConfigurationException;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentPaymentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.entity.embeddable.ShipmentPaymentConfigurationEmbeddable;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.entity.TenantEntity;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DeliveryAreaMode;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentCapacityPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DepartmentWorkTransferMode;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DefaultPickupPointType;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.FullPickupPointPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.OversizedLockerShipmentPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointDefaultsPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointLifecyclePolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointLockerPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.PickupPointMaxShipmentSize;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.PickupPointPreference;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointSelectionPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.SuspendedPickupPointShipmentPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.UncoveredPostalCodePolicy;

class TenantConfigurationDtoMapperTest {

    @Test
    void shouldMapConfigurationDtoToModel() {
        final TenantConfiguration configuration =
                TenantConfigurationDtoMapper.toModelConfiguration(TenantTestFixtures.configurationDto());

        assertTrueConfiguration(configuration);
    }

    private void assertTrueConfiguration(final TenantConfiguration configuration) {
        assertNotNull(configuration);
        assertEquals(31.5, configuration.getShipmentLimits().getMaxWeight());
        assertEquals(4, configuration.getDeliveryTimeConfiguration().getMaxDeliveryDays());
        assertEquals(true, configuration.isEnabled(Feature.EXPRESS_SHIPPING));
    }

    @Test
    void shouldMapDepartmentPoliciesBothWays() {
        final DepartmentConfigurationDto dto = new DepartmentConfigurationDto(true, false, true, false,
                new DepartmentDeliveryAreaPolicyDto(DeliveryAreaModeDto.RADIUS, 40, false, true,
                        UncoveredPostalCodePolicyDto.ASSIGN_NEAREST),
                new DepartmentConnectionPolicyDto(2, 250, true, false),
                new DepartmentLifecyclePolicyDto(true, true, DepartmentWorkTransferModeDto.AUTOMATIC, 30),
                new DepartmentCapacityPolicyDto(1500, 90, true, 25),
                new DepartmentCourierAssignmentPolicyDto(true, CourierAssignmentDateFieldDto.DESTINATION_ARRIVAL,
                        CourierAssignmentWindowTypeDto.TIME_OF_DAY, LocalTime.of(8, 0), LocalTime.of(12, 0),
                        "Europe/Warsaw", 5, 15, 24, 3, 500));

        final DepartmentConfiguration configuration = TenantConfigurationDtoMapper.toModelDepartmentConfiguration(dto);

        assertEquals(DeliveryAreaMode.RADIUS, configuration.getDeliveryAreaPolicy().getDeliveryAreaMode());
        assertEquals(2, configuration.getConnectionPolicy().getSortingCenterConnectionCount());
        assertEquals(DepartmentWorkTransferMode.AUTOMATIC,
                configuration.getLifecyclePolicy().getWorkTransferOnDeactivation());
        assertEquals(dto, TenantConfigurationDtoMapper.toDtoDepartmentConfiguration(configuration));
    }

    @Test
    void shouldUseDefaultDepartmentPoliciesWhenRequestOmitsThem() {
        final DepartmentConfiguration configuration = TenantConfigurationDtoMapper.toModelDepartmentConfiguration(
                new DepartmentConfigurationDto(false, true, false, false));

        assertEquals(DepartmentCapacityPolicy.defaultConfiguration().getDefaultDailyCapacity(),
                configuration.getCapacityPolicy().getDefaultDailyCapacity());
        assertEquals(UncoveredPostalCodePolicy.WARN,
                configuration.getDeliveryAreaPolicy().getUncoveredPostalCodePolicy());
    }

    @Test
    void shouldMapPickupPointConfigurationBothWays() {
        final PickupPointConfiguration configuration = new PickupPointConfiguration(
                new PickupPointDefaultsPolicy(DefaultPickupPointType.PARCEL_LOCKER, false, true,
                        PickupPointMaxShipmentSize.SMALL, PickupPointMaxShipmentSize.BIG, true, "07:00", "21:00",
                        false, "10:00", "13:00", false),
                null,
                new PickupPointLockerPolicy(30, 12, OversizedLockerShipmentPolicy.RETURN_TO_DEPARTMENT, 5),
                new PickupPointSelectionPolicy(10, PickupPointPreference.PARCEL_LOCKER, 5,
                        FullPickupPointPolicy.REJECT, true),
                null,
                new PickupPointLifecyclePolicy(false, SuspendedPickupPointShipmentPolicy.WAIT, false, 14));

        final PickupPointConfigurationDto dto = TenantConfigurationDtoMapper.toDtoPickupPointConfiguration(configuration);
        final PickupPointConfiguration mappedBack = TenantConfigurationDtoMapper.toModelPickupPointConfiguration(dto);

        assertEquals(DefaultPickupPointTypeDto.PARCEL_LOCKER, dto.defaultsPolicy().defaultType());
        assertEquals(RecipientVerificationMethodDto.PICKUP_CODE, dto.collectionPolicy().verificationMethod());
        assertEquals(dto, TenantConfigurationDtoMapper.toDtoPickupPointConfiguration(mappedBack));
        assertEquals(SuspendedPickupPointShipmentPolicy.WAIT,
                mappedBack.getLifecyclePolicy().getSuspendedPointShipmentPolicy());
    }

    @Test
    void shouldDefaultPaymentDeadlineTo72Hours() {
        final ShipmentPaymentConfiguration configuration = TenantConfigurationDtoMapper.toModelShipmentPaymentConfiguration(
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), null, null));

        assertEquals(72, configuration.getPaymentDeadlineHours());
        assertEquals(72, ShipmentPaymentConfiguration.defaultConfiguration().getPaymentDeadlineHours());
    }

    @Test
    void shouldMapPaymentDeadlineHours() {
        final ShipmentPaymentConfiguration configuration = TenantConfigurationDtoMapper.toModelShipmentPaymentConfiguration(
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 24, null));

        assertEquals(24, configuration.getPaymentDeadlineHours());
    }

    @Test
    void shouldRejectNonPositivePaymentDeadline() {
        assertThrows(InvalidTenantConfigurationException.class, () ->
                TenantConfigurationDtoMapper.toModelShipmentPaymentConfiguration(new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"),
                        CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 0, null)));
        assertThrows(InvalidTenantConfigurationException.class, () ->
                TenantConfigurationDtoMapper.toModelShipmentPaymentConfiguration(new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"),
                        CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), -5, null)));
    }

    @Test
    void shouldDisablePaymentsByDefault() {
        assertFalse(ShipmentPaymentConfiguration.defaultConfiguration().isPaymentsEnabled());
        assertFalse(new ShipmentPaymentConfiguration().isPaymentsEnabled());
    }

    @Test
    void shouldDefaultPaymentsDisabledWhenMissingInCachedConfiguration() {
        final ShipmentPaymentConfiguration configuration = TenantConfigurationDtoMapper.toModelShipmentPaymentConfiguration(
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 24, null));

        assertFalse(configuration.isPaymentsEnabled());
    }

    @Test
    void shouldRoundTripPaymentsEnabled() {
        final ShipmentPaymentConfigurationDto dto =
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 24, true);

        final ShipmentPaymentConfiguration model = TenantConfigurationDtoMapper.toModelShipmentPaymentConfiguration(dto);

        assertTrue(model.isPaymentsEnabled());
        assertEquals(dto, TenantConfigurationDtoMapper.toDtoShipmentPaymentConfiguration(model));
    }

    @Test
    void shouldRoundTripSellerBillingSettings() {
        final ShipmentPaymentConfigurationDto dto = new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"),
                CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 24, true, "ul. Żółkiewskiego 5", "00-950", "Łódź", "PL",
                "PL61109010140000071219812874");

        final ShipmentPaymentConfiguration model = TenantConfigurationDtoMapper.toModelShipmentPaymentConfiguration(dto);

        assertEquals("ul. Żółkiewskiego 5", model.getBillingStreet());
        assertEquals("PL61109010140000071219812874", model.getBankAccount());
        assertEquals(dto, TenantConfigurationDtoMapper.toDtoShipmentPaymentConfiguration(model));
        assertEquals(dto, TenantConfigurationDtoMapper.toDtoShipmentPaymentConfiguration(
                ShipmentPaymentConfigurationEmbeddable.from(model).toModel()));
    }

    @Test
    void shouldKeepPaymentAmountsAsExactTwoDecimalMoney() {
        final ShipmentPaymentConfiguration model = TenantConfigurationDtoMapper.toModelShipmentPaymentConfiguration(
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000"), CashOnDeliveryPaymentMethodDto.BOTH,
                        new BigDecimal("0.1").add(new BigDecimal("0.2")), 24, null));

        assertEquals(new BigDecimal("5000.00"), model.getMaxCashOnDeliveryAmount());
        assertEquals(new BigDecimal("0.30"), model.getRequireInsuranceAboveValue());
    }


    @Test
    void shouldReturnNullForNullInput() {
        assertNull(TenantConfigurationDtoMapper.toModelConfiguration(null));
    }
}
