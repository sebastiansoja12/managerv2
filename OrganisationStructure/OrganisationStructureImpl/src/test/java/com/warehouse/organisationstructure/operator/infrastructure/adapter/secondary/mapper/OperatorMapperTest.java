package com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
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

import com.warehouse.organisationstructure.OperatorTestFixtures;
import com.warehouse.organisationstructure.api.dto.DeliveryAreaModeDto;
import com.warehouse.organisationstructure.api.dto.DepartmentCapacityPolicyDto;
import com.warehouse.organisationstructure.api.dto.DepartmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.DepartmentConnectionPolicyDto;
import com.warehouse.organisationstructure.api.dto.DepartmentDeliveryAreaPolicyDto;
import com.warehouse.organisationstructure.api.dto.DepartmentLifecyclePolicyDto;
import com.warehouse.organisationstructure.api.dto.DepartmentWorkTransferModeDto;
import com.warehouse.organisationstructure.api.dto.OperatorDto;
import com.warehouse.organisationstructure.api.dto.OperatorIdDto;
import com.warehouse.organisationstructure.api.dto.OperatorStatusDto;
import com.warehouse.organisationstructure.api.dto.DefaultPickupPointTypeDto;
import com.warehouse.organisationstructure.api.dto.PickupPointConfigurationDto;
import com.warehouse.organisationstructure.api.dto.RecipientVerificationMethodDto;
import com.warehouse.organisationstructure.api.dto.UncoveredPostalCodePolicyDto;
import com.warehouse.organisationstructure.api.dto.CashOnDeliveryPaymentMethodDto;
import com.warehouse.organisationstructure.api.dto.ShipmentPaymentConfigurationDto;
import com.warehouse.organisationstructure.operatorconfiguration.domain.exception.InvalidOperatorConfigurationException;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.ShipmentPaymentConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.entity.embeddable.ShipmentPaymentConfigurationEmbeddable;
import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.infrastructure.adapter.secondary.entity.OperatorEntity;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DeliveryAreaMode;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DepartmentCapacityPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DepartmentConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DepartmentWorkTransferMode;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DefaultPickupPointType;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.FullPickupPointPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OversizedLockerShipmentPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointDefaultsPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointLifecyclePolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointLockerPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointMaxShipmentSize;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointPreference;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointSelectionPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.SuspendedPickupPointShipmentPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.UncoveredPostalCodePolicy;

class OperatorMapperTest {

    @Test
    void shouldMapOperatorToEntity() {
        final OperatorEntity entity = OperatorMapper.toEntity(OperatorTestFixtures.operator());

        assertEquals(OperatorTestFixtures.OPERATOR_ID, entity.getOperatorId());
        assertEquals(OperatorTestFixtures.REGISTERING_USER_ID, entity.getRegisteringUserId());
        assertEquals(OperatorTestFixtures.TAX_ID, entity.getTaxId());
        assertEquals("Example Logistics", entity.getCompanyName());
        assertEquals(OperatorTestFixtures.CREATED_AT, entity.getCreatedAt());
    }

    @Test
    void shouldMapEntityToOperatorAndBack() {
        final OperatorEntity entity = OperatorMapper.toEntity(OperatorTestFixtures.operator());

        final Operator operator = OperatorMapper.toModel(entity);

        assertEquals(OperatorTestFixtures.OPERATOR_ID, operator.getOperatorId());
        assertEquals("Example Logistics", operator.getCompanyName());
        assertEquals(entity.getStatus(), operator.getStatus());
        assertThat(OperatorMapper.toEntity(operator)).isEqualToComparingFieldByField(entity);
    }

    @Test
    void shouldMapOperatorToDtoWithConfiguration() {
        final OperatorDto dto = OperatorMapper.toDto(new OperatorView(OperatorTestFixtures.operator().snapshot(),
                OperatorTestFixtures.configuration()));

        assertEquals(OperatorTestFixtures.OPERATOR_ID, dto.operatorId());
        assertEquals(OperatorStatusDto.ACTIVE, dto.status());
        assertNotNull(dto.configuration());
        assertEquals(31.5, dto.configuration().shipmentConfiguration().shipmentLimits().maxWeight());
        assertEquals(8, dto.configuration().deliveryTimeConfiguration().sameDayDeliveryHours());
    }

    @Test
    void shouldMapConfigurationDtoToModel() {
        final OperatorConfiguration configuration =
                OperatorMapper.toModelConfiguration(OperatorTestFixtures.configurationDto());

        assertTrueConfiguration(configuration);
    }

    @Test
    void shouldMapOperatorIdToDto() {
        final OperatorIdDto dto = OperatorMapper.toDtoId(OperatorTestFixtures.OPERATOR_ID);

        assertEquals(OperatorTestFixtures.OPERATOR_ID.value(), dto.value());
    }

    @Test
    void shouldReturnNullForNullInputs() {
        assertNull(OperatorMapper.toModel(null));
        assertNull(OperatorMapper.toDto(null));
        assertNull(OperatorMapper.toModelConfiguration(null));
    }

    private void assertTrueConfiguration(final OperatorConfiguration configuration) {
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

        final DepartmentConfiguration configuration = OperatorMapper.toModelDepartmentConfiguration(dto);

        assertEquals(DeliveryAreaMode.RADIUS, configuration.getDeliveryAreaPolicy().getDeliveryAreaMode());
        assertEquals(2, configuration.getConnectionPolicy().getSortingCenterConnectionCount());
        assertEquals(DepartmentWorkTransferMode.AUTOMATIC,
                configuration.getLifecyclePolicy().getWorkTransferOnDeactivation());
        assertEquals(dto, OperatorMapper.toDtoDepartmentConfiguration(configuration));
    }

    @Test
    void shouldUseDefaultDepartmentPoliciesWhenRequestOmitsThem() {
        final DepartmentConfiguration configuration = OperatorMapper.toModelDepartmentConfiguration(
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

        final PickupPointConfigurationDto dto = OperatorMapper.toDtoPickupPointConfiguration(configuration);
        final PickupPointConfiguration mappedBack = OperatorMapper.toModelPickupPointConfiguration(dto);

        assertEquals(DefaultPickupPointTypeDto.PARCEL_LOCKER, dto.defaultsPolicy().defaultType());
        assertEquals(RecipientVerificationMethodDto.PICKUP_CODE, dto.collectionPolicy().verificationMethod());
        assertEquals(dto, OperatorMapper.toDtoPickupPointConfiguration(mappedBack));
        assertEquals(SuspendedPickupPointShipmentPolicy.WAIT,
                mappedBack.getLifecyclePolicy().getSuspendedPointShipmentPolicy());
    }

    @Test
    void shouldDefaultPaymentDeadlineTo72Hours() {
        final ShipmentPaymentConfiguration configuration = OperatorMapper.toModelShipmentPaymentConfiguration(
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), null, null));

        assertEquals(72, configuration.getPaymentDeadlineHours());
        assertEquals(72, ShipmentPaymentConfiguration.defaultConfiguration().getPaymentDeadlineHours());
    }

    @Test
    void shouldMapPaymentDeadlineHours() {
        final ShipmentPaymentConfiguration configuration = OperatorMapper.toModelShipmentPaymentConfiguration(
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 24, null));

        assertEquals(24, configuration.getPaymentDeadlineHours());
    }

    @Test
    void shouldRejectNonPositivePaymentDeadline() {
        assertThrows(InvalidOperatorConfigurationException.class, () ->
                OperatorMapper.toModelShipmentPaymentConfiguration(new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"),
                        CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 0, null)));
        assertThrows(InvalidOperatorConfigurationException.class, () ->
                OperatorMapper.toModelShipmentPaymentConfiguration(new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"),
                        CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), -5, null)));
    }

    @Test
    void shouldDisablePaymentsByDefault() {
        assertFalse(ShipmentPaymentConfiguration.defaultConfiguration().isPaymentsEnabled());
        assertFalse(new ShipmentPaymentConfiguration().isPaymentsEnabled());
    }

    @Test
    void shouldDefaultPaymentsDisabledWhenMissingInCachedConfiguration() {
        final ShipmentPaymentConfiguration configuration = OperatorMapper.toModelShipmentPaymentConfiguration(
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 24, null));

        assertFalse(configuration.isPaymentsEnabled());
    }

    @Test
    void shouldRoundTripPaymentsEnabled() {
        final ShipmentPaymentConfigurationDto dto =
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 24, true);

        final ShipmentPaymentConfiguration model = OperatorMapper.toModelShipmentPaymentConfiguration(dto);

        assertTrue(model.isPaymentsEnabled());
        assertEquals(dto, OperatorMapper.toDtoShipmentPaymentConfiguration(model));
    }

    @Test
    void shouldRoundTripSellerBillingSettings() {
        final ShipmentPaymentConfigurationDto dto = new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"),
                CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 24, true, "ul. Żółkiewskiego 5", "00-950", "Łódź", "PL",
                "PL61109010140000071219812874");

        final ShipmentPaymentConfiguration model = OperatorMapper.toModelShipmentPaymentConfiguration(dto);

        assertEquals("ul. Żółkiewskiego 5", model.getBillingStreet());
        assertEquals("PL61109010140000071219812874", model.getBankAccount());
        assertEquals(dto, OperatorMapper.toDtoShipmentPaymentConfiguration(model));
        assertEquals(dto, OperatorMapper.toDtoShipmentPaymentConfiguration(
                ShipmentPaymentConfigurationEmbeddable.from(model).toModel()));
    }

    @Test
    void shouldKeepPaymentAmountsAsExactTwoDecimalMoney() {
        final ShipmentPaymentConfiguration model = OperatorMapper.toModelShipmentPaymentConfiguration(
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000"), CashOnDeliveryPaymentMethodDto.BOTH,
                        new BigDecimal("0.1").add(new BigDecimal("0.2")), 24, null));

        assertEquals(new BigDecimal("5000.00"), model.getMaxCashOnDeliveryAmount());
        assertEquals(new BigDecimal("0.30"), model.getRequireInsuranceAboveValue());
    }
}
