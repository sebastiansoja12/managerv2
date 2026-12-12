package com.warehouse.logistics.infrastructure.adapter.secondary;

import java.time.LocalDateTime;
import java.util.Locale;

import com.warehouse.auth.UserApiService;
import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import com.warehouse.process.ProcessHubApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.dto.*;
import com.warehouse.process.infrastructure.event.DeliveryCollectCommunicationEvent;
import com.warehouse.process.infrastructure.event.DeliveryCompletionCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentAcceptanceCommunicationEvent;
import com.warehouse.process.infrastructure.event.ShipmentOutForDeliveryCommunicationEvent;
import com.warehouse.process.infrastructure.event.SupplierAssignmentCommunicationEvent;
import com.warehouse.terminal.DeviceInformation;
import com.warehouse.terminal.DeviceUserType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProcessHubServiceAdapter implements ProcessHubServicePort {

    private static final Logger log = LoggerFactory.getLogger(ProcessHubServiceAdapter.class);

    private final ProcessHubApiService processHubApiService;

    private final UserApiService userApiService;

    private final ProcessHubEventPublisher processHubEventPublisher;

    public ProcessHubServiceAdapter(final ProcessHubApiService processHubApiService,
                                    final UserApiService userApiService,
                                    final ProcessHubEventPublisher processHubEventPublisher) {
        this.processHubApiService = processHubApiService;
        this.userApiService = userApiService;
        this.processHubEventPublisher = processHubEventPublisher;
    }

    @Override
    public void registerDeliveryCollect(final ProcessCommunication communication) {
        this.processHubEventPublisher.publish(new DeliveryCollectCommunicationEvent(
                communication.processId(),
                ServiceType.LOGISTICS_ORCHESTRATOR,
                communication.targetService(),
                communication.processType(),
                LocalDateTime.now(),
                communication.request(),
                communication.response(),
                communication.faultDescription()));
    }

    @Override
    public void registerSupplierAssignment(final ProcessCommunication communication) {
        this.processHubEventPublisher.publish(new SupplierAssignmentCommunicationEvent(
                communication.processId(),
                ServiceType.LOGISTICS_ORCHESTRATOR,
                communication.targetService(),
                communication.processType(),
                LocalDateTime.now(),
                communication.request(),
                communication.response(),
                communication.faultDescription()));
    }

    @Override
    public void registerShipmentOutForDelivery(final ProcessCommunication communication) {
        this.processHubEventPublisher.publish(new ShipmentOutForDeliveryCommunicationEvent(
                communication.processId(),
                ServiceType.LOGISTICS_ORCHESTRATOR,
                communication.targetService(),
                communication.processType(),
                LocalDateTime.now(),
                communication.request(),
                communication.response(),
                communication.faultDescription()));
    }

    @Override
    public void registerDeliveryCompletion(final ProcessCommunication communication) {
        this.processHubEventPublisher.publish(new DeliveryCompletionCommunicationEvent(
                communication.processId(),
                ServiceType.LOGISTICS_ORCHESTRATOR,
                communication.targetService(),
                communication.processType(),
                LocalDateTime.now(),
                communication.request(),
                communication.response(),
                communication.faultDescription()));
    }

    @Override
    public void registerShipmentAcceptance(final ProcessCommunication communication) {
        this.processHubEventPublisher.publish(new ShipmentAcceptanceCommunicationEvent(
                communication.processId(),
                ServiceType.LOGISTICS_ORCHESTRATOR,
                communication.targetService(),
                communication.processType(),
                LocalDateTime.now(),
                communication.request(),
                communication.response(),
                communication.faultDescription()));
    }

    @Override
    public ProcessId initialize(final DeviceInformation deviceInformation, final String request) {
        final DeviceInformationDto dto = new DeviceInformationDto(
                new DeviceIdDto(deviceInformation.getDeviceId().value()),
                new DepartmentCodeDto(deviceInformation.getDepartmentCode().value()),
                getUserIdByUsername(deviceInformation.getUsername()),
                resolveDeviceType(deviceInformation.getDeviceType()),
                resolveDeviceUserType(deviceInformation.getDeviceUserType()),
                deviceInformation.getVersion()
        );
        final ProcessIdDto processId = this.processHubApiService
                .initialize(new InitializeProcessRequestDto(dto, request));
        log.info("Initialized process in ProcessHub: {}", processId.value());
        return new ProcessId(processId.value());
    }

    private UserIdDto getUserIdByUsername(final String username) {
        final UserDto user = this.userApiService.findByUsername(username);
        return new UserIdDto(user.userId().value());
    }

    private DeviceTypeDto resolveDeviceType(final DeviceType deviceType) {
        try {
            return DeviceTypeDto.valueOf(deviceType.name().toUpperCase(Locale.ROOT));
        } catch (final IllegalArgumentException ex) {
            log.warn("Unsupported device type [{}], fallback to TERMINAL", deviceType);
            return DeviceTypeDto.TERMINAL;
        }
    }

    private DeviceUserTypeDto resolveDeviceUserType(final DeviceUserType deviceUserType) {
        if (DeviceUserType.SUPPLIER.equals(deviceUserType)) {
            return DeviceUserTypeDto.SUPPLIER;
        }
        return DeviceUserTypeDto.OPERATOR;
    }
}
