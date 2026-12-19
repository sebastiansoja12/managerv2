package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.exception.ProcessFailureDetails;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.deliveryhandover.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryhandover.domain.vo.SupplierConfigRequirements;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.SupplierConfigurationRequestDto;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.exception.SupplierConfigurationNotFoundException;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.SupplierConfigurationCommunicationEvent;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierConfigurationDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

import java.time.Instant;
import java.util.Optional;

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
    public SupplierConfigRequirements getSupplierConfigRequirements(final ProcessId processId) {
        return operatorContextProvider.currentContext()
                .map(OperatorDetails::userId)
                .flatMap(userId -> findConfiguration(processId, userId))
                .map(configuration ->
                        new SupplierConfigRequirements(
                                configuration.isEnabled(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE),
                                configuration.isEnabled(SupplierSetting.REQUIRE_DELIVERY_SCAN),
                                configuration.isEnabled(SupplierSetting.SKIP_INVALID_SHIPMENTS),
                                configuration.isEnabled(SupplierSetting.REQUIRE_PROOF_OF_DELIVERY))
                )
                .orElseThrow(() -> new SupplierConfigurationNotFoundException(ProcessFailureDetails.now(processId,
                        ServiceType.DELIVERY_OPERATION.name(), ServiceType.SUPPLIER_SERVICE_MANAGEMENT.name(),
                                "Supplier configuration not found")));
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
                ProcessType.HANDOVER,
                serviceCall));
    }
}
