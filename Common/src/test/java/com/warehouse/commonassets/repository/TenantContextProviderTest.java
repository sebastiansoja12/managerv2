package com.warehouse.commonassets.repository;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantContextProviderTest {

    @Test
    void shouldReturnIdentifiersFromCurrentContext() {
        final TenantId tenantId = TenantId.of(1L);
        final UserId userId = new UserId(2L);
        final DepartmentId departmentId = new DepartmentId(3L);
        final TenantContextProvider provider = () -> Optional.of(
                new TenantDetails(tenantId, userId, departmentId));

        assertEquals(tenantId, provider.currentTenantId());
        assertEquals(userId, provider.currentUserId());
        assertEquals(departmentId, provider.currentDepartmentId());
    }

    @Test
    void shouldThrowWhenCurrentContextIsMissing() {
        final TenantContextProvider provider = Optional::empty;

        assertEquals("Tenant context is required",
                assertThrows(IllegalStateException.class, provider::currentTenantId).getMessage());
        assertEquals("User context is required",
                assertThrows(IllegalStateException.class, provider::currentUserId).getMessage());
        assertEquals("Department context is required",
                assertThrows(IllegalStateException.class, provider::currentDepartmentId).getMessage());
    }

    @Test
    void shouldThrowWhenIdentifierIsMissingFromCurrentContext() {
        final TenantContextProvider provider = () -> Optional.of(new TenantDetails(null, null, null));

        assertThrows(IllegalStateException.class, provider::currentTenantId);
        assertThrows(IllegalStateException.class, provider::currentUserId);
        assertThrows(IllegalStateException.class, provider::currentDepartmentId);
    }
}
