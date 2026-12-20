package com.warehouse.organisationstructure.operator.infrastructure.adapter.primary.mapper;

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
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.DeliveryAreaMode;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DepartmentCapacityPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DepartmentConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.DepartmentWorkTransferMode;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.DefaultPickupPointType;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.FullPickupPointPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.OversizedLockerShipmentPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointDefaultsPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointLifecyclePolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointLockerPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.PickupPointMaxShipmentSize;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.PickupPointPreference;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.PickupPointSelectionPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.SuspendedPickupPointShipmentPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.UncoveredPostalCodePolicy;

class OperatorResponseMapperTest {

    @Test
    void shouldMapOperatorToDtoWithConfiguration() {
        final OperatorDto dto = OperatorResponseMapper.toDto(new OperatorView(OperatorTestFixtures.operator().snapshot(),
                OperatorTestFixtures.configuration()));

        assertEquals(OperatorTestFixtures.OPERATOR_ID, dto.operatorId());
        assertEquals(OperatorStatusDto.ACTIVE, dto.status());
        assertNotNull(dto.configuration());
        assertEquals(31.5, dto.configuration().shipmentConfiguration().shipmentLimits().maxWeight());
        assertEquals(8, dto.configuration().deliveryTimeConfiguration().sameDayDeliveryHours());
    }

    @Test
    void shouldMapOperatorIdToDto() {
        final OperatorIdDto dto = OperatorResponseMapper.toDtoId(OperatorTestFixtures.OPERATOR_ID);

        assertEquals(OperatorTestFixtures.OPERATOR_ID.value(), dto.value());
    }


    @Test
    void shouldReturnNullForNullInput() {
        assertNull(OperatorResponseMapper.toDto(null));
    }
}
