package com.warehouse.deliverycollect.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.deliverycollect.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliverycollect.domain.vo.PickupRequirements;
import com.warehouse.deliverycollect.infrastructure.adapter.secondary.api.SupplierConfigurationRequestDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.SupplierConfigurationCommunicationEvent;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierConfigurationDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

public class SupplierConfigurationServiceAdapter implements SupplierConfigurationServicePort {

    private final SupplierConfigurationApiService supplierConfigurationApiService;

    private final OperatorContextProvider operatorContextProvider;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final ObjectConvertToStringService objectConvertToStringService;

    public SupplierConfigurationServiceAdapter(final SupplierConfigurationApiService supplierConfigurationApiService,
                                               final OperatorContextProvider operatorContextProvider,
                                               final ProcessHubEventPublisher processHubEventPublisher,
                                               final ObjectConvertToStringService objectConvertToStringService) {
        this.supplierConfigurationApiService = supplierConfigurationApiService;
        this.operatorContextProvider = operatorContextProvider;
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public PickupRequirements findPickupRequirements(final ProcessId processId) {
        return operatorContextProvider.currentContext()
                .map(OperatorDetails::userId)
                .flatMap(userId -> findConfiguration(processId, userId))
                .map(configuration -> new PickupRequirements(
                        configuration.isEnabled(SupplierSetting.REQUIRE_PICKUP_SCAN),
                        configuration.isEnabled(SupplierSetting.SKIP_INVALID_SHIPMENTS)))
                .orElseGet(PickupRequirements::none);
    }

    private Optional<SupplierConfigurationDto> findConfiguration(final ProcessId processId, final UserId userId) {
        final String requestLog = objectConvertToStringService.convertToString(
                new SupplierConfigurationRequestDto(userId));
        final Optional<SupplierConfigurationDto> configuration;
        final Instant startedAt = Instant.now();
        try {
            configuration = supplierConfigurationApiService.findByUserId(userId);
        } catch (final RuntimeException exception) {
            publishCommunication(processId, ServiceCall.failed(startedAt, requestLog, exception));
            throw exception;
        }
        publishCommunication(processId, ServiceCall.succeeded(startedAt, requestLog,
                objectConvertToStringService.convertToString(configuration.orElse(null))));
        return configuration;
    }

    private void publishCommunication(final ProcessId processId,
                                      final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new SupplierConfigurationCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.SUPPLIER_SERVICE_MANAGEMENT,
                ProcessType.COLLECT,
                serviceCall));
    }
}
