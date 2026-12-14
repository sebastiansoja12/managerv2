package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import java.time.LocalDateTime;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.deliveryhandover.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.SupplierConfigurationRequestDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.SupplierConfigurationCommunicationEvent;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierConfigurationDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

public class SupplierConfigurationServiceAdapter implements SupplierConfigurationServicePort {

    private static final String REQUIRE_RECIPIENT_SIGNATURE = "REQUIRE_RECIPIENT_SIGNATURE";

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
    public boolean isRecipientSignatureRequired(final ProcessId processId) {
        return operatorContextProvider.currentContext()
                .map(OperatorDetails::userId)
                .flatMap(userId -> findConfiguration(processId, userId))
                .map(configuration -> configuration.isEnabled(REQUIRE_RECIPIENT_SIGNATURE))
                .orElse(false);
    }

    private Optional<SupplierConfigurationDto> findConfiguration(final ProcessId processId, final UserId userId) {
        final String requestLog = objectConvertToStringService.convertToString(
                new SupplierConfigurationRequestDto(userId));
        final Optional<SupplierConfigurationDto> configuration;
        try {
            configuration = supplierConfigurationApiService.findByUserId(userId);
        } catch (final RuntimeException exception) {
            publishCommunication(processId, requestLog, null, exception.getMessage());
            throw exception;
        }
        publishCommunication(processId, requestLog,
                objectConvertToStringService.convertToString(configuration.orElse(null)), null);
        return configuration;
    }

    private void publishCommunication(final ProcessId processId,
                                      final String requestLog,
                                      final String responseLog,
                                      final String faultDescription) {
        processHubEventPublisher.publish(new SupplierConfigurationCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.SUPPLIER_SERVICE_MANAGEMENT,
                ProcessType.HANDOVER,
                LocalDateTime.now(),
                requestLog,
                responseLog,
                faultDescription));
    }
}
