package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.mapper;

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

class TenantMapperTest {

    @Test
    void shouldMapTenantToEntity() {
        final TenantEntity entity = TenantMapper.toEntity(TenantTestFixtures.tenant());

        assertEquals(TenantTestFixtures.TENANT_ID, entity.getTenantId());
        assertEquals(TenantTestFixtures.REGISTERING_USER_ID, entity.getRegisteringUserId());
        assertEquals(TenantTestFixtures.TAX_ID, entity.getTaxId());
        assertEquals("Example Logistics", entity.getCompanyName());
        assertEquals(TenantTestFixtures.CREATED_AT, entity.getCreatedAt());
    }

    @Test
    void shouldMapEntityToTenantAndBack() {
        final TenantEntity entity = TenantMapper.toEntity(TenantTestFixtures.tenant());

        final Tenant tenant = TenantMapper.toModel(entity);

        assertEquals(TenantTestFixtures.TENANT_ID, tenant.getTenantId());
        assertEquals("Example Logistics", tenant.getCompanyName());
        assertEquals(entity.getStatus(), tenant.getStatus());
        assertThat(TenantMapper.toEntity(tenant)).isEqualToComparingFieldByField(entity);
    }


    @Test
    void shouldReturnNullForNullInput() {
        assertNull(TenantMapper.toModel(null));
    }
}
