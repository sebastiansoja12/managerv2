package com.warehouse.organisationstructure.operator.domain.port.primary;

import com.warehouse.commonassets.enumeration.GeocodingProvider.ConfigurationField;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operator.domain.model.CreateOperatorCommand;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.application.port.primary.result.OperatorView;
import com.warehouse.organisationstructure.operator.domain.model.Operator;
import com.warehouse.organisationstructure.operator.domain.model.OperatorFactory;
import com.warehouse.organisationstructure.operator.domain.model.UpdateOperatorCommand;
import com.warehouse.organisationstructure.operator.domain.service.OperatorService;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorGeocodingConfiguration;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorProvisioningDetails;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class OperatorPortImpl implements OperatorPort {

    private final OperatorService operatorService;
    private final OperatorFactory operatorFactory;

    public OperatorPortImpl(final OperatorService operatorService, final OperatorFactory operatorFactory) {
        this.operatorService = operatorService;
        this.operatorFactory = operatorFactory;
    }

    @Override
    public List<OperatorView> getAll() {
        return operatorService.getAll();
    }

    @Override
    public OperatorView getById(final OperatorId operatorId) {
        return operatorService.getById(operatorId);
    }

    @Override
    public boolean exists(final OperatorId operatorId) {
        return operatorService.exists(operatorId);
    }

    @Override
    public boolean isActive(final OperatorId operatorId) {
        return operatorService.isActive(operatorId);
    }

    @Override
    public OperatorId create(final CreateOperatorCommand command) {
        validateCreateCommand(command);
        final OperatorId operatorId = operatorService.nextOperatorId();
        final OperatorProvisioningDetails provisioningDetails = toProvisioningDetails(command);
        final Operator operator = operatorFactory.create(operatorId, command.details(), provisioningDetails);
        operatorService.create(operator, command.configuration());
        return operatorId;
    }

    @Override
    public OperatorView update(final OperatorId operatorId, final UpdateOperatorCommand command) {
        validateUpdateCommand(command);
        return operatorService.update(operatorId, command);
    }

    @Override
    public Set<OperatorId> findAllActive() {
        return operatorService.getAll().stream()
                .map(view -> view.operator().operatorId())
                .collect(Collectors.toSet());
    }

    @Override
    public void assignRegisteringUser(final OperatorId operatorId, final UserId userId) {
        operatorService.assignRegisteringUser(operatorId, userId);
    }

    private void validateCreateCommand(final CreateOperatorCommand command) {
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

    private void validateUpdateCommand(final UpdateOperatorCommand command) {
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

    private OperatorProvisioningDetails toProvisioningDetails(final CreateOperatorCommand command) {
        final CreateOperatorCommand.FirstDepartment firstDepartment = command.firstDepartment();
        final OperatorProvisioningDetails.FirstDepartment provisioningDepartment =
                new OperatorProvisioningDetails.FirstDepartment(
                        firstDepartment.departmentCode(),
                        firstDepartment.city(),
                        firstDepartment.street(),
                        firstDepartment.postalCode(),
                        firstDepartment.countryCode(),
                        firstDepartment.openingHours(),
                        firstDepartment.departmentType()
                );
        return new OperatorProvisioningDetails(
                command.userFirstName(),
                command.userLastName(),
                command.username(),
                command.password(),
                command.language(),
                command.email(),
                command.geocodingConfiguration(),
                provisioningDepartment
        );
    }
}
