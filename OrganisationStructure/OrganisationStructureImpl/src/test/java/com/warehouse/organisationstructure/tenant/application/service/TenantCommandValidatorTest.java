package com.warehouse.organisationstructure.tenant.application.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.GeocodingProvider;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantGeocodingConfiguration;

class TenantCommandValidatorTest {

    private final TenantCommandValidator validator = new TenantCommandValidator();

    @Test
    void shouldAcceptValidCreateCommand() {
        assertDoesNotThrow(() -> validator.validate(TenantTestFixtures.createCommand()));
    }

    @Test
    void shouldRejectCreateCommandWithoutFirstDepartment() {
        assertRejected(TenantTestFixtures.createCommand(TenantTestFixtures.geocodingConfiguration(), null),
                "First department data is required to create tenant");
    }

    @Test
    void shouldRejectCreateCommandWithBlankDepartmentCode() {
        final CreateTenantCommand.FirstDepartment department = new CreateTenantCommand.FirstDepartment(
                " ", "Wroclaw", "Rynek 1", "50-001", "PL", "08:00-16:00", "DEPOT");

        assertRejected(TenantTestFixtures.createCommand(TenantTestFixtures.geocodingConfiguration(), department),
                "First department code is required to create tenant");
    }

    @Test
    void shouldRejectCreateCommandWithoutGeocoding() {
        assertRejected(TenantTestFixtures.createCommand(null, firstDepartment()),
                "Geocoding configuration is required to create tenant");
    }

    @Test
    void shouldRejectCreateCommandWithDisabledGeocoding() {
        final TenantGeocodingConfiguration disabled = new TenantGeocodingConfiguration(null, null, "key", null,
                null, null, false, GeocodingProvider.POSITION_STACK);

        assertRejected(TenantTestFixtures.createCommand(disabled, firstDepartment()),
                "Geocoding configuration must be enabled to create tenant");
    }

    @Test
    void shouldRejectCreateCommandWithBlankProviderField() {
        final TenantGeocodingConfiguration withoutKey = new TenantGeocodingConfiguration(null, null, " ", null,
                null, null, true, GeocodingProvider.POSITION_STACK);

        assertRejected(TenantTestFixtures.createCommand(withoutKey, firstDepartment()),
                "Geocoding field API_KEY is required for provider POSITION_STACK");
    }

    @Test
    void shouldRejectUpdateCommandWithoutConfiguration() {
        final UpdateTenantCommand source = TenantTestFixtures.updateCommand();
        final UpdateTenantCommand command = new UpdateTenantCommand(source.taxId(), source.supportsLockers(),
                source.supportsInternationalShipping(), source.supportsCashOnDelivery(), source.contactPhone(),
                source.contactEmail(), source.companyName(), source.contractStartDate(), source.contractEndDate(),
                source.foundedDate(), null, source.status());

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validate(command));

        assertEquals("Tenant configuration is required to update tenant", exception.getMessage());
    }

    private CreateTenantCommand.FirstDepartment firstDepartment() {
        return TenantTestFixtures.createCommand().firstDepartment();
    }

    private void assertRejected(final CreateTenantCommand command, final String message) {
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validate(command));
        assertEquals(message, exception.getMessage());
    }
}
