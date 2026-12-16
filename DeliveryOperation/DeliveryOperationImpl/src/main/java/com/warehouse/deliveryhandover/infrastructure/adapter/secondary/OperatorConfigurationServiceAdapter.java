package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.OperatorConfigurationRequestDto;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentDeliveryConfigurationDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.OperatorConfigurationCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

public class OperatorConfigurationServiceAdapter implements OperatorConfigurationServicePort {

    private final OperatorConfigurationApiService operatorConfigurationApiService;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final ObjectConvertToStringService objectConvertToStringService;

    public OperatorConfigurationServiceAdapter(final OperatorConfigurationApiService operatorConfigurationApiService,
                                               final ProcessHubEventPublisher processHubEventPublisher,
                                               final ObjectConvertToStringService objectConvertToStringService) {
        this.operatorConfigurationApiService = operatorConfigurationApiService;
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public boolean isHandoverTokenRequired() {
        return requiresHandoverToken(findDeliveryConfiguration());
    }

    @Override
    public boolean isHandoverTokenRequired(final ProcessId processId) {
        final String requestLog = objectConvertToStringService.convertToString(
                new OperatorConfigurationRequestDto(processId));
        final Optional<ShipmentDeliveryConfigurationDto> configuration;
        final Instant startedAt = Instant.now();
        try {
            configuration = findDeliveryConfiguration();
        } catch (final RuntimeException exception) {
            publishCommunication(processId, ServiceCall.failed(startedAt, requestLog, exception));
            throw exception;
        }
        publishCommunication(processId, ServiceCall.succeeded(startedAt, requestLog,
                objectConvertToStringService.convertToString(configuration.orElse(null))));
        return requiresHandoverToken(configuration);
    }

    private Optional<ShipmentDeliveryConfigurationDto> findDeliveryConfiguration() {
        return Optional.ofNullable(operatorConfigurationApiService.getCurrentShipmentConfiguration())
                .map(ShipmentConfigurationDto::deliveryConfiguration);
    }

    private boolean requiresHandoverToken(final Optional<ShipmentDeliveryConfigurationDto> configuration) {
        return configuration.map(ShipmentDeliveryConfigurationDto::requireHandoverToken).orElse(false);
    }

    private void publishCommunication(final ProcessId processId,
                                      final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new OperatorConfigurationCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.ORGANISATION_STRUCTURE,
                ProcessType.HANDOVER,
                serviceCall));
    }
}
