package com.warehouse.organisationstructure.tenant.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantFailureReason;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

class TenantTest {

    private static final Instant NOW = Instant.parse("2026-12-21T09:00:00Z");

    @Test
    void shouldExposeSnapshotWithProvisioningDetails() {
        final TenantSnapshot snapshot = TenantTestFixtures.tenant().snapshot();

        assertEquals(TenantTestFixtures.TENANT_ID, snapshot.tenantId());
        assertEquals(TenantTestFixtures.TAX_ID, snapshot.taxId());
        assertEquals("Example Logistics", snapshot.companyName());
        assertEquals("WRO-1", snapshot.provisioningDetails().firstDepartment().departmentCode());
    }

    @Test
    void shouldUpdateDetailsAndKeepIdentity() {
        final Tenant tenant = TenantTestFixtures.tenant();
        final TenantDetails newDetails = new TenantDetails(TaxId.of("1112223344"), false, false, true,
                "+48999000111", "new@example.com", "Renamed Logistics", LocalDate.of(2027, 1, 1),
                LocalDate.of(2028, 1, 1), LocalDate.of(2019, 1, 1));

        tenant.update(newDetails, TenantStatus.SUSPENDED, NOW);

        final TenantSnapshot snapshot = tenant.snapshot();
        assertEquals(newDetails, tenant.state().details());
        assertEquals(TenantStatus.SUSPENDED, snapshot.status());
        assertEquals(NOW, snapshot.updatedAt());
        assertEquals(TenantTestFixtures.TENANT_ID, snapshot.tenantId());
        assertEquals(TenantTestFixtures.REGISTERING_USER_ID, snapshot.registeringUserId());
        assertEquals(TenantTestFixtures.CREATED_AT, snapshot.createdAt());
        assertEquals(TenantTestFixtures.provisioningDetails(), snapshot.provisioningDetails());
    }

    @Test
    void shouldRefuseUpdateWithoutTaxId() {
        final Tenant tenant = TenantTestFixtures.tenant();
        final TenantDetails details = detailsWith(null, "Example Logistics");

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> tenant.update(details, TenantStatus.ACTIVE, NOW));

        assertEquals(TenantFailureReason.TAX_ID_REQUIRED.message(), exception.getMessage());
    }

    @Test
    void shouldRefuseUpdateWithoutCompanyName() {
        final Tenant tenant = TenantTestFixtures.tenant();
        final TenantDetails details = detailsWith(TenantTestFixtures.TAX_ID, null);

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> tenant.update(details, TenantStatus.ACTIVE, NOW));

        assertEquals(TenantFailureReason.COMPANY_NAME_REQUIRED.message(), exception.getMessage());
    }

    @Test
    void shouldRefuseUpdateWithBlankCompanyName() {
        final Tenant tenant = TenantTestFixtures.tenant();
        final TenantDetails details = detailsWith(TenantTestFixtures.TAX_ID, "  ");

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> tenant.update(details, TenantStatus.ACTIVE, NOW));

        assertEquals(TenantFailureReason.COMPANY_NAME_REQUIRED.message(), exception.getMessage());
    }

    @Test
    void shouldRefuseUpdateWithoutStatus() {
        final Tenant tenant = TenantTestFixtures.tenant();

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> tenant.update(TenantTestFixtures.details(), null, NOW));

        assertEquals(TenantFailureReason.STATUS_REQUIRED.message(), exception.getMessage());
    }

    @Test
    void shouldAssignRegisteringUser() {
        final Tenant tenant = TenantTestFixtures.tenant();

        tenant.assignRegisteringUser(TenantTestFixtures.REGISTERING_USER_ID, NOW);

        assertEquals(TenantTestFixtures.REGISTERING_USER_ID, tenant.snapshot().registeringUserId());
        assertEquals(NOW, tenant.snapshot().updatedAt());
    }

    private TenantDetails detailsWith(final TaxId taxId, final String companyName) {
        return new TenantDetails(taxId, true, true, false, "+48123123123", "ops@example.com", companyName,
                TenantTestFixtures.CONTRACT_START, TenantTestFixtures.CONTRACT_END,
                TenantTestFixtures.FOUNDED_DATE);
    }
}
