package com.warehouse.organisationstructure.tenant.infrastructure.adapter.primary.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;

class TenantRequestMapperTest {

    @Test
    void shouldMapCreateRequestToCommand() {
        final CreateTenantCommand command = TenantRequestMapper.toCommand(
                TenantTestFixtures.createApiRequest()
        );

        assertEquals("Jan", command.userFirstName());
        assertEquals("j.kowalski", command.username());
        assertEquals(TenantTestFixtures.TAX_ID, command.taxId());
        assertEquals("Example Logistics", command.companyName());
        assertNotNull(command.configuration());
        assertEquals("WRO-1", command.firstDepartment().departmentCode());
    }

    @Test
    void shouldMapUpdateRequestToCommand() {
        final UpdateTenantCommand command = TenantRequestMapper.toCommand(
                TenantTestFixtures.updateApiRequest()
        );

        assertEquals("5259998877", command.taxId().value());
        assertEquals("Updated Logistics", command.companyName());
        assertEquals(TenantStatus.SUSPENDED, command.status());
        assertNotNull(command.configuration());
        assertEquals(31.5, command.configuration().getShipmentLimits().getMaxWeight());
    }
}
