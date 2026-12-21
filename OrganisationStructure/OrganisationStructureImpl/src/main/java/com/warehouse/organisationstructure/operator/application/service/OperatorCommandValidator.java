package com.warehouse.organisationstructure.operator.application.service;

import com.warehouse.commonassets.enumeration.GeocodingProvider.ConfigurationField;
import com.warehouse.organisationstructure.operator.application.port.primary.command.CreateOperatorCommand;
import com.warehouse.organisationstructure.operator.application.port.primary.command.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorGeocodingConfiguration;

public class OperatorCommandValidator {

    public void validate(final CreateOperatorCommand command) {
        if (command.firstDepartment() == null) {
            throw new IllegalArgumentException("First department data is required to create operator");
        }
        if (command.firstDepartment().departmentCode() == null || command.firstDepartment().departmentCode().isBlank()) {
            throw new IllegalArgumentException("First department code is required to create operator");
        }
        validateGeocodingConfiguration(command.geocodingConfiguration());
    }

    private void validateGeocodingConfiguration(final OperatorGeocodingConfiguration configuration) {
        if (configuration == null || configuration.provider() == null) {
            throw new IllegalArgumentException("Geocoding configuration is required to create operator");
        }
        if (!configuration.enabled()) {
            throw new IllegalArgumentException("Geocoding configuration must be enabled to create operator");
        }
        for (final ConfigurationField field : configuration.provider().getActiveFields()) {
            if (isBlank(valueFor(field, configuration))) {
                throw new IllegalArgumentException("Geocoding field " + field + " is required for provider "
                        + configuration.provider());
            }
        }
    }

    private String valueFor(final ConfigurationField field, final OperatorGeocodingConfiguration configuration) {
        return switch (field) {
            case API_USER_NAME -> configuration.apiUserName();
            case API_PASSWORD -> configuration.apiPassword();
            case API_KEY -> configuration.apiKey();
            case CLIENT_NUMBER -> configuration.clientNumber();
            case ACCESS_TOKEN -> configuration.accessToken();
            case REFRESH_TOKEN -> configuration.refreshToken();
        };
    }

    private boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }

    public void validate(final UpdateOperatorCommand command) {
        if (command.taxId() == null) {
            throw new IllegalArgumentException("Tax id is required to update operator");
        }
        if (command.companyName() == null || command.companyName().isBlank()) {
            throw new IllegalArgumentException("Company name is required to update operator");
        }
        if (command.configuration() == null) {
            throw new IllegalArgumentException("Operator configuration is required to update operator");
        }
    }
}
