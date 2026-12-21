package com.warehouse.organisationstructure.operator.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.organisationstructure.OperatorTestFixtures;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorFailureReason;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorStatus;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorDetails;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;

class OperatorTest {

    private static final Instant NOW = Instant.parse("2026-12-21T09:00:00Z");

    @Test
    void shouldExposeSnapshotWithProvisioningDetails() {
        final OperatorSnapshot snapshot = OperatorTestFixtures.operator().snapshot();

        assertEquals(OperatorTestFixtures.OPERATOR_ID, snapshot.operatorId());
        assertEquals(OperatorTestFixtures.TAX_ID, snapshot.taxId());
        assertEquals("Example Logistics", snapshot.companyName());
        assertEquals("WRO-1", snapshot.provisioningDetails().firstDepartment().departmentCode());
    }

    @Test
    void shouldUpdateDetailsAndKeepIdentity() {
        final Operator operator = OperatorTestFixtures.operator();
        final OperatorDetails newDetails = new OperatorDetails(TaxId.of("1112223344"), false, false, true,
                "+48999000111", "new@example.com", "Renamed Logistics", LocalDate.of(2027, 1, 1),
                LocalDate.of(2028, 1, 1), LocalDate.of(2019, 1, 1));

        operator.update(newDetails, OperatorStatus.SUSPENDED, NOW);

        final OperatorSnapshot snapshot = operator.snapshot();
        assertEquals(newDetails, operator.state().details());
        assertEquals(OperatorStatus.SUSPENDED, snapshot.status());
        assertEquals(NOW, snapshot.updatedAt());
        assertEquals(OperatorTestFixtures.OPERATOR_ID, snapshot.operatorId());
        assertEquals(OperatorTestFixtures.REGISTERING_USER_ID, snapshot.registeringUserId());
        assertEquals(OperatorTestFixtures.CREATED_AT, snapshot.createdAt());
        assertEquals(OperatorTestFixtures.provisioningDetails(), snapshot.provisioningDetails());
    }

    @Test
    void shouldRefuseUpdateWithoutTaxId() {
        final Operator operator = OperatorTestFixtures.operator();
        final OperatorDetails details = detailsWith(null, "Example Logistics");

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> operator.update(details, OperatorStatus.ACTIVE, NOW));

        assertEquals(OperatorFailureReason.TAX_ID_REQUIRED.message(), exception.getMessage());
    }

    @Test
    void shouldRefuseUpdateWithoutCompanyName() {
        final Operator operator = OperatorTestFixtures.operator();
        final OperatorDetails details = detailsWith(OperatorTestFixtures.TAX_ID, null);

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> operator.update(details, OperatorStatus.ACTIVE, NOW));

        assertEquals(OperatorFailureReason.COMPANY_NAME_REQUIRED.message(), exception.getMessage());
    }

    @Test
    void shouldRefuseUpdateWithBlankCompanyName() {
        final Operator operator = OperatorTestFixtures.operator();
        final OperatorDetails details = detailsWith(OperatorTestFixtures.TAX_ID, "  ");

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> operator.update(details, OperatorStatus.ACTIVE, NOW));

        assertEquals(OperatorFailureReason.COMPANY_NAME_REQUIRED.message(), exception.getMessage());
    }

    @Test
    void shouldRefuseUpdateWithoutStatus() {
        final Operator operator = OperatorTestFixtures.operator();

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> operator.update(OperatorTestFixtures.details(), null, NOW));

        assertEquals(OperatorFailureReason.STATUS_REQUIRED.message(), exception.getMessage());
    }

    @Test
    void shouldAssignRegisteringUser() {
        final Operator operator = OperatorTestFixtures.operator();

        operator.assignRegisteringUser(OperatorTestFixtures.REGISTERING_USER_ID, NOW);

        assertEquals(OperatorTestFixtures.REGISTERING_USER_ID, operator.snapshot().registeringUserId());
        assertEquals(NOW, operator.snapshot().updatedAt());
    }

    private OperatorDetails detailsWith(final TaxId taxId, final String companyName) {
        return new OperatorDetails(taxId, true, true, false, "+48123123123", "ops@example.com", companyName,
                OperatorTestFixtures.CONTRACT_START, OperatorTestFixtures.CONTRACT_END,
                OperatorTestFixtures.FOUNDED_DATE);
    }
}
