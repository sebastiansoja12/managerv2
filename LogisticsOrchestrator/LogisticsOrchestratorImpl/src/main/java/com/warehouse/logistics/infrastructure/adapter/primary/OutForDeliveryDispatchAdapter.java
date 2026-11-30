package com.warehouse.logistics.infrastructure.adapter.primary;

import com.warehouse.logistics.application.port.primary.DeviceAgentPort;
import com.warehouse.logistics.application.port.primary.DeviceValidatorPort;
import com.warehouse.logistics.application.port.primary.ProcessInitializerPort;
import com.warehouse.logistics.application.port.primary.ShipmentOutForDeliveryPort;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryResult;
import com.warehouse.logistics.configuration.LogisticsSoapWebServiceConfiguration;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.OutForDeliveryMapper;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.JaxbDeviceInformationMapper;
import java.time.LocalDateTime;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.validator.DeviceAccessValidator;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ProcessResponseChangedEvent;
import com.warehouse.terminal.DeviceInformation;
import com.warehouse.terminal.jaxb.OutForDeliveryRequest;
import com.warehouse.terminal.jaxb.OutForDeliveryResponse;
import com.warehouse.xmlconverter.XmlToStringService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Endpoint
public class OutForDeliveryDispatchAdapter {

    private static final Logger log = LoggerFactory.getLogger(OutForDeliveryDispatchAdapter.class);

    private final ProcessInitializerPort processInitializerPort;

    private final DeviceValidatorPort deviceValidatorPort;

    private final DeviceAgentPort deviceAgentPort;

    private final ShipmentOutForDeliveryPort shipmentOutForDeliveryPort;

    private final OutForDeliveryMapper outForDeliveryMapper;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final XmlToStringService xmlToStringService;

    public OutForDeliveryDispatchAdapter(final ProcessInitializerPort processInitializerPort,
                                  final DeviceValidatorPort deviceValidatorPort,
                                  final DeviceAgentPort deviceAgentPort,
                                  final ShipmentOutForDeliveryPort shipmentOutForDeliveryPort,
                                  final OutForDeliveryMapper outForDeliveryMapper,
                                  final ProcessHubEventPublisher processHubEventPublisher,
                                  final XmlToStringService xmlToStringService) {
        this.processInitializerPort = processInitializerPort;
        this.deviceValidatorPort = deviceValidatorPort;
        this.deviceAgentPort = deviceAgentPort;
        this.shipmentOutForDeliveryPort = shipmentOutForDeliveryPort;
        this.outForDeliveryMapper = outForDeliveryMapper;
        this.processHubEventPublisher = processHubEventPublisher;
        this.xmlToStringService = xmlToStringService;
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE,
            localPart = "OutForDeliveryRequest")
    @ResponsePayload
    public OutForDeliveryResponse processOutForDeliveryRequest(
            @RequestPayload final OutForDeliveryRequest outForDeliveryRequest) {
        final DeviceInformation deviceInformation =
                JaxbDeviceInformationMapper.map(outForDeliveryRequest.getDeviceInformation());

        log.info("Detected out for delivery request from device: ID - {}, Version - {}, Responsible User - {}, "
                        + "Department - {}",
                deviceInformation.getDeviceId().value(), deviceInformation.getVersion(),
                deviceInformation.getUsername(), deviceInformation.getDepartmentCode().value());

        final ProcessId processId = processInitializerPort.initializeProcess(deviceInformation,
                xmlToStringService.convertToString(outForDeliveryRequest));
        LogisticsProcessContext.setProcessId(processId);
        log.info("Out for delivery process initialized in orchestrator flow: {}", processId.value());

        deviceValidatorPort.validateDevice(processId, ProcessType.OUT_FOR_DELIVERY, deviceInformation);

        deviceAgentPort.updateDeviceIfNeed(deviceInformation);

        final ShipmentOutForDeliveryResult result = shipmentOutForDeliveryPort.sendOutForDelivery(
                outForDeliveryMapper.map(processId, outForDeliveryRequest));

        final OutForDeliveryResponse outForDeliveryResponse = outForDeliveryMapper.map(processId, result);
        publishResponseChangedEvent(processId, outForDeliveryResponse);
        return outForDeliveryResponse;
    }

    private void publishResponseChangedEvent(final ProcessId processId,
                                             final OutForDeliveryResponse outForDeliveryResponse) {
        processHubEventPublisher.publish(new ProcessResponseChangedEvent(processId, ServiceType.LOGISTICS_ORCHESTRATOR,
                LocalDateTime.now(), xmlToStringService.convertToString(outForDeliveryResponse)));
    }
}
