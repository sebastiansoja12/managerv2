package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import java.time.LocalDateTime;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.deliveryreturn.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.SupplierConfigurationRequestDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.SupplierConfigurationResponseDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.SupplierConfigurationCommunicationEvent;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.supplier.api.dto.SupplierConfigurationDto;
import com.warehouse.xmlconverter.XmlToStringService;

public class SupplierConfigurationServiceAdapter implements SupplierConfigurationServicePort {

    private static final String COPY_DEPARTMENT_CODE_FROM_DEVICE = "COPY_DEPARTMENT_CODE_FROM_DEVICE";

    private final SupplierConfigurationApiService supplierConfigurationApiService;

    private final OperatorContextProvider operatorContextProvider;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final XmlToStringService xmlToStringService;

    public SupplierConfigurationServiceAdapter(final SupplierConfigurationApiService supplierConfigurationApiService,
                                               final OperatorContextProvider operatorContextProvider,
                                               final ProcessHubEventPublisher processHubEventPublisher,
                                               final XmlToStringService xmlToStringService) {
        this.supplierConfigurationApiService = supplierConfigurationApiService;
        this.operatorContextProvider = operatorContextProvider;
        this.processHubEventPublisher = processHubEventPublisher;
        this.xmlToStringService = xmlToStringService;
    }

    @Override
    public boolean isDepartmentCodeCopiedFromDevice(final ProcessId processId) {
        return operatorContextProvider.currentContext()
                .map(OperatorDetails::userId)
                .flatMap(userId -> findConfiguration(processId, userId))
                .map(configuration -> configuration.isEnabled(COPY_DEPARTMENT_CODE_FROM_DEVICE))
                .orElse(false);
    }

    private Optional<SupplierConfigurationDto> findConfiguration(final ProcessId processId, final UserId userId) {
        final String requestLog = xmlToStringService.convertToString(
                new SupplierConfigurationRequestDto(userId.value()));
        final Optional<SupplierConfigurationDto> configuration;
        try {
            configuration = supplierConfigurationApiService.findByUserId(userId);
        } catch (final RuntimeException exception) {
            publishCommunication(processId, requestLog, null, exception.getMessage());
            throw exception;
        }
        publishCommunication(processId, requestLog, xmlToStringService.convertToString(configuration
                .map(SupplierConfigurationResponseDto::new)
                .orElseGet(SupplierConfigurationResponseDto::new)), null);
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
                ProcessType.RETURN,
                LocalDateTime.now(),
                requestLog,
                responseLog,
                faultDescription));
    }
}
