package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.TenantConfigurationRequestDto;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentDeliveryConfigurationDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.TenantConfigurationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

import java.time.Instant;
import java.util.Optional;

public class TenantConfigurationServiceAdapter implements TenantConfigurationServicePort {

    private final TenantConfigurationApiService tenantConfigurationApiService;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final ObjectConvertToStringService objectConvertToStringService;

    public TenantConfigurationServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService,
                                               final ProcessHubEventPublisher processHubEventPublisher,
                                               final ObjectConvertToStringService objectConvertToStringService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public ReceiverPolicy getReceiverPolicy() {
        return determineReceiverPolicy(findDeliveryConfiguration());
    }

    @Override
    public ReceiverPolicy getReceiverPolicy(final ProcessId processId) {
        final String requestLog = objectConvertToStringService.convertToString(
                new TenantConfigurationRequestDto(processId));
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
        return determineReceiverPolicy(configuration);
    }

    private Optional<ShipmentDeliveryConfigurationDto> findDeliveryConfiguration() {
        return Optional.ofNullable(tenantConfigurationApiService.getCurrentShipmentConfiguration())
                .map(ShipmentConfigurationDto::deliveryConfiguration);
    }

    private ReceiverPolicy determineReceiverPolicy(final Optional<ShipmentDeliveryConfigurationDto> configuration) {
        return configuration.map(config -> new ReceiverPolicy(config.requireHandoverToken(),
                config.allowNeighbourDelivery(), config.allowSafePlaceDelivery())).orElse(ReceiverPolicy.none());
    }

    private void publishCommunication(final ProcessId processId,
                                      final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new TenantConfigurationCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.ORGANISATION_STRUCTURE,
                ProcessType.HANDOVER,
                serviceCall));
    }
}
