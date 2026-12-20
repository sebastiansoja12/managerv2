package com.warehouse.organisationstructure.operator.application.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.GeocodingProvider;
import com.warehouse.organisationstructure.OperatorTestFixtures;
import com.warehouse.organisationstructure.operator.application.port.primary.command.CreateOperatorCommand;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorGeocodingConfiguration;

class OperatorCommandValidatorTest {

    private final OperatorCommandValidator validator = new OperatorCommandValidator();

    @Test
    void shouldAcceptValidCreateCommand() {
        assertDoesNotThrow(() -> validator.validate(OperatorTestFixtures.createCommand()));
    }

    @Test
    void shouldRejectCreateCommandWithoutFirstDepartment() {
        assertRejected(OperatorTestFixtures.createCommand(OperatorTestFixtures.geocodingConfiguration(), null),
                "First department data is required to create operator");
    }

    @Test
    void shouldRejectCreateCommandWithBlankDepartmentCode() {
        final CreateOperatorCommand.FirstDepartment department = new CreateOperatorCommand.FirstDepartment(
                " ", "Wroclaw", "Rynek 1", "50-001", "PL", "08:00-16:00", "DEPOT");

        assertRejected(OperatorTestFixtures.createCommand(OperatorTestFixtures.geocodingConfiguration(), department),
                "First department code is required to create operator");
    }

    @Test
    void shouldRejectCreateCommandWithoutGeocoding() {
        assertRejected(OperatorTestFixtures.createCommand(null, firstDepartment()),
                "Geocoding configuration is required to create operator");
    }

    @Test
    void shouldRejectCreateCommandWithDisabledGeocoding() {
        final OperatorGeocodingConfiguration disabled = new OperatorGeocodingConfiguration(null, null, "key", null,
                null, null, false, GeocodingProvider.POSITION_STACK);

        assertRejected(OperatorTestFixtures.createCommand(disabled, firstDepartment()),
                "Geocoding configuration must be enabled to create operator");
    }

    @Test
    void shouldRejectCreateCommandWithBlankProviderField() {
        final OperatorGeocodingConfiguration withoutKey = new OperatorGeocodingConfiguration(null, null, " ", null,
                null, null, true, GeocodingProvider.POSITION_STACK);

        assertRejected(OperatorTestFixtures.createCommand(withoutKey, firstDepartment()),
                "Geocoding field API_KEY is required for provider POSITION_STACK");
    }

    @Test
    void shouldRejectUpdateCommandWithoutConfiguration() {
        final UpdateOperatorCommand source = OperatorTestFixtures.updateCommand();
        final UpdateOperatorCommand command = new UpdateOperatorCommand(source.taxId(), source.supportsLockers(),
                source.supportsInternationalShipping(), source.supportsCashOnDelivery(), source.contactPhone(),
                source.contactEmail(), source.companyName(), source.contractStartDate(), source.contractEndDate(),
                source.foundedDate(), null, source.status());

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validate(command));

        assertEquals("Operator configuration is required to update operator", exception.getMessage());
    }

    private CreateOperatorCommand.FirstDepartment firstDepartment() {
        return OperatorTestFixtures.createCommand().firstDepartment();
    }

    private void assertRejected(final CreateOperatorCommand command, final String message) {
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> validator.validate(command));
        assertEquals(message, exception.getMessage());
    }
}
