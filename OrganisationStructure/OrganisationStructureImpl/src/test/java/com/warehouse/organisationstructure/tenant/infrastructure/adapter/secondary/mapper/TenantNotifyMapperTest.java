package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.department.api.event.TenantInitialDepartmentCreateEvent;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

class TenantNotifyMapperTest {

    @Test
    void shouldMapTenantSnapshotToDepartmentEvent() {
        final TenantSnapshot snapshot = TenantTestFixtures.tenant().snapshot();
        final UserId adminUserId = new UserId(4444L);

        final TenantInitialDepartmentCreateEvent event = TenantDepartmentNotifyMapper.toEvent(snapshot, adminUserId);

        assertEquals(TenantTestFixtures.TENANT_ID, event.tenantId());
        assertEquals(adminUserId, event.adminUserId());
        assertEquals("WRO-1", event.departmentCode().getValue());
        assertEquals("Example Logistics", event.companyName());
        assertEquals(TenantTestFixtures.TAX_ID.value(), event.taxId());
        assertEquals("Wroclaw", event.city());
        assertEquals("WAREHOUSE", event.departmentType());
    }

    @Test
    void shouldMapTenantSnapshotToUserEventAndCallback() {
        final UserId userId = new UserId(4444L);
        final CapturedUserId reservedUserId = new CapturedUserId();
        final CapturedUserId capturedUserId = new CapturedUserId();

        final com.warehouse.auth.event.TenantCreatedEvent event =
                TenantUserNotifyMapper.toEvent(
                        TenantTestFixtures.tenant().snapshot(),
                        reservedUserId::capture,
                        capturedUserId::capture
                );
        event.getBeforeUserCreated().accept(userId);
        event.getUserCreatedId().accept(userId);

        assertEquals("Jan", event.getRegisteringUser().firstName());
        assertEquals("j.kowalski", event.getRegisteringUser().username());
        assertEquals("WRO-1", event.getRegisteringUser().departmentCode().value());
        assertEquals(TenantTestFixtures.TENANT_ID.value(), event.getRegisteringUser().tenantId().value());
        assertEquals(userId, reservedUserId.value);
        assertEquals(userId, capturedUserId.value);
    }

    private static class CapturedUserId {
        private UserId value;

        private void capture(final UserId userId) {
            value = userId;
        }
    }
}
