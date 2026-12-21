package com.warehouse.logistics.infrastructure.adapter.primary;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.application.port.primary.DeviceAgentPort;
import com.warehouse.logistics.application.port.primary.DeviceValidatorPort;
import com.warehouse.logistics.application.port.primary.ProcessInitializerPort;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.JaxbDeviceInformationMapper;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.dto.ProcessStatusDto;
import com.warehouse.process.infrastructure.event.ProcessFinishEvent;
import com.warehouse.process.infrastructure.event.ProcessResponseChangedEvent;
import com.warehouse.terminal.DeviceInformation;
import com.warehouse.terminal.jaxb.ProcessResponseType;
import com.warehouse.terminal.jaxb.TerminalProcessRequestType;
import com.warehouse.xmlconverter.XmlToStringService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TerminalProcessExecutor {

    private static final Logger log = LoggerFactory.getLogger(TerminalProcessExecutor.class);

    private final ProcessInitializerPort processInitializerPort;

    private final DeviceValidatorPort deviceValidatorPort;

    private final DeviceAgentPort deviceAgentPort;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final XmlToStringService xmlToStringService;

    private final TerminalRequestLogFormatter terminalRequestLogFormatter;

    public TerminalProcessExecutor(final ProcessInitializerPort processInitializerPort,
                                   final DeviceValidatorPort deviceValidatorPort,
                                   final DeviceAgentPort deviceAgentPort,
                                   final ProcessHubEventPublisher processHubEventPublisher,
                                   final XmlToStringService xmlToStringService,
                                   final TerminalRequestLogFormatter terminalRequestLogFormatter) {
        this.processInitializerPort = processInitializerPort;
        this.deviceValidatorPort = deviceValidatorPort;
        this.deviceAgentPort = deviceAgentPort;
        this.processHubEventPublisher = processHubEventPublisher;
        this.xmlToStringService = xmlToStringService;
        this.terminalRequestLogFormatter = terminalRequestLogFormatter;
    }

    public <R extends TerminalProcessRequestType, S extends ProcessResponseType> S execute(
            final R request, final TerminalProcessHandler<R, S> handler) {
        final DeviceInformation deviceInformation = JaxbDeviceInformationMapper.map(request.getDeviceInformation());

        log.info("Detected {} request from device: ID - {}, Version - {}, Responsible User - {}, Department - {}",
                handler.processType(), deviceInformation.getDeviceId().value(), deviceInformation.getVersion(),
                deviceInformation.getUsername(), deviceInformation.getDepartmentCode().value());

        final ProcessId processId = processInitializerPort.initializeProcess(deviceInformation,
                terminalRequestLogFormatter.format(request));
        log.info("{} process initialized in orchestrator flow: {}", handler.processType(), processId.value());

        try {
            deviceValidatorPort.validateDevice(processId, handler.processType(), deviceInformation);
            deviceAgentPort.updateDeviceIfNeed(deviceInformation);

            final S response = handler.handle(new TerminalProcessContext(processId, deviceInformation), request);

            processHubEventPublisher.publish(new ProcessResponseChangedEvent(processId,
                    ServiceType.LOGISTICS_ORCHESTRATOR, LocalDateTime.now(), xmlToStringService.convertToString(response)));
            return response;
        } catch (final RuntimeException exception) {
            log.error("{} process {} failed: {}", handler.processType(), processId.value(), exception.getMessage(),
                    exception);
            processHubEventPublisher.publish(new ProcessFinishEvent(processId, ServiceType.LOGISTICS_ORCHESTRATOR,
                    ProcessStatusDto.FAILURE, LocalDateTime.now(), exception.getMessage()));
            throw exception;
        }
    }
}
