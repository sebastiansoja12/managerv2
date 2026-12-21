package com.warehouse.logistics.infrastructure.adapter.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.application.port.primary.DeviceAgentPort;
import com.warehouse.logistics.application.port.primary.DeviceValidatorPort;
import com.warehouse.logistics.application.port.primary.ProcessInitializerPort;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.dto.ProcessStatusDto;
import com.warehouse.process.infrastructure.event.ProcessFinishEvent;
import com.warehouse.process.infrastructure.event.ProcessResponseChangedEvent;
import com.warehouse.terminal.DeviceInformation;
import com.warehouse.terminal.jaxb.DeviceType;
import com.warehouse.terminal.jaxb.DeviceUserTypeEnum;
import com.warehouse.terminal.jaxb.HandoverDetailType;
import com.warehouse.terminal.jaxb.HandoverDetailsType;
import com.warehouse.terminal.jaxb.HandoverRequest;
import com.warehouse.terminal.jaxb.HandoverResponse;
import com.warehouse.terminal.jaxb.MissedRequest;
import com.warehouse.terminal.jaxb.MissedResponse;
import com.warehouse.xmlconverter.XmlToStringService;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;

class TerminalProcessExecutorTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("8d3e0f4a-5b6c-4d7e-9f8a-0b1c2d3e4f5a"));

    private final ProcessInitializerPort processInitializerPort = mock(ProcessInitializerPort.class);
    private final DeviceValidatorPort deviceValidatorPort = mock(DeviceValidatorPort.class);
    private final DeviceAgentPort deviceAgentPort = mock(DeviceAgentPort.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final XmlToStringService xmlToStringService = mock(XmlToStringService.class);

    private final TerminalProcessExecutor executor = new TerminalProcessExecutor(processInitializerPort,
            deviceValidatorPort, deviceAgentPort, processHubEventPublisher, xmlToStringService,
            new TerminalRequestLogFormatter(xmlToStringService));

    @Test
    void shouldRunCommonFlowAroundHandlerAndPublishResponse() {
        final MissedRequest request = new MissedRequest();
        request.setDeviceInformation(device());
        final MissedResponse response = new MissedResponse();
        when(xmlToStringService.convertToString(request)).thenReturn("<request/>");
        when(xmlToStringService.convertToString(response)).thenReturn("<response/>");
        when(processInitializerPort.initializeProcess(any(DeviceInformation.class), eq("<request/>"))).thenReturn(PROCESS_ID);

        final RecordingHandler handler = new RecordingHandler(response);

        assertSame(response, executor.execute(request, handler));

        assertEquals(PROCESS_ID, handler.context.processId());
        assertEquals("TL:1", handler.context.deviceInformation().getDeviceId().value());
        final InOrder order = inOrder(processInitializerPort, deviceValidatorPort, deviceAgentPort, processHubEventPublisher);
        order.verify(processInitializerPort).initializeProcess(any(DeviceInformation.class), eq("<request/>"));
        order.verify(deviceValidatorPort).validateDevice(eq(PROCESS_ID), eq(ProcessType.MISS), any(DeviceInformation.class));
        order.verify(deviceAgentPort).updateDeviceIfNeed(any(DeviceInformation.class));
        order.verify(processHubEventPublisher).publish(argThat((ProcessResponseChangedEvent event) ->
                PROCESS_ID.equals(event.getProcessLogId())
                        && event.getServiceType() == ServiceType.LOGISTICS_ORCHESTRATOR
                        && "<response/>".equals(event.getResponse())));
    }

    @Test
    void shouldFinishProcessWithFailureAndRethrowWhenStepFails() {
        final MissedRequest request = new MissedRequest();
        request.setDeviceInformation(device());
        final IllegalStateException failure = new IllegalStateException("Role WAREHOUSE is not allowed to run MISS process");
        when(xmlToStringService.convertToString(request)).thenReturn("<request/>");
        when(processInitializerPort.initializeProcess(any(DeviceInformation.class), eq("<request/>"))).thenReturn(PROCESS_ID);
        doThrow(failure).when(deviceValidatorPort)
                .validateDevice(eq(PROCESS_ID), eq(ProcessType.MISS), any(DeviceInformation.class));

        final RecordingHandler handler = new RecordingHandler(new MissedResponse());

        assertSame(failure, assertThrows(IllegalStateException.class, () -> executor.execute(request, handler)));

        assertNull(handler.context);
        verify(processHubEventPublisher).publish(argThat((ProcessFinishEvent event) ->
                PROCESS_ID.equals(event.getProcessLogId())
                        && event.getProcessStatus() == ProcessStatusDto.FAILURE
                        && failure.getMessage().equals(event.getFaultDescription())));
        verify(processHubEventPublisher, never()).publish(any(ProcessResponseChangedEvent.class));
    }

    @Test
    void shouldInitializeProcessWithMaskedRequest() {
        final XmlToStringService realXmlToStringService = new XmlToStringServiceImpl();
        final TerminalProcessExecutor handoverExecutor = new TerminalProcessExecutor(processInitializerPort,
                deviceValidatorPort, deviceAgentPort, processHubEventPublisher, realXmlToStringService,
                new TerminalRequestLogFormatter(realXmlToStringService));
        final HandoverDetailType emptyCodeDetail = new HandoverDetailType();
        emptyCodeDetail.setTrackingNumber("TRK-001");
        emptyCodeDetail.setHandoverCode("");
        final HandoverDetailType handoverDetail = new HandoverDetailType();
        handoverDetail.setTrackingNumber("TRK-002");
        handoverDetail.setHandoverCode("123456");
        final HandoverDetailsType handoverDetails = new HandoverDetailsType();
        handoverDetails.getHandoverDetail().add(emptyCodeDetail);
        handoverDetails.getHandoverDetail().add(handoverDetail);
        final HandoverRequest request = new HandoverRequest();
        request.setDeviceInformation(device());
        request.setHandoverDetails(handoverDetails);
        when(processInitializerPort.initializeProcess(any(DeviceInformation.class), anyString())).thenReturn(PROCESS_ID);

        handoverExecutor.execute(request, new HandoverRecordingHandler());

        final ArgumentCaptor<String> storedRequest = ArgumentCaptor.forClass(String.class);
        verify(processInitializerPort).initializeProcess(any(DeviceInformation.class), storedRequest.capture());
        assertFalse(storedRequest.getValue().contains("123456"));
        assertTrue(storedRequest.getValue().contains("HandoverCode>******</"));
        assertTrue(storedRequest.getValue().contains("TRK-001"));
        assertTrue(storedRequest.getValue().contains("TRK-002"));
        assertEquals("123456", handoverDetail.getHandoverCode());
    }

    private static DeviceType device() {
        final DeviceType device = new DeviceType();
        device.setDeviceID("TL:1");
        device.setDepartmentCode("KT1");
        device.setResponsibleUser("courier");
        device.setVersion("1.0.0");
        device.setDeviceType("TERMINAL");
        device.setDeviceUserType(DeviceUserTypeEnum.SUPPLIER);
        return device;
    }

    private static final class HandoverRecordingHandler implements TerminalProcessHandler<HandoverRequest, HandoverResponse> {

        @Override
        public ProcessType processType() {
            return ProcessType.HANDOVER;
        }

        @Override
        public HandoverResponse handle(final TerminalProcessContext context, final HandoverRequest request) {
            return new HandoverResponse();
        }
    }

    private static final class RecordingHandler implements TerminalProcessHandler<MissedRequest, MissedResponse> {

        private final MissedResponse response;

        private TerminalProcessContext context;

        private RecordingHandler(final MissedResponse response) {
            this.response = response;
        }

        @Override
        public ProcessType processType() {
            return ProcessType.MISS;
        }

        @Override
        public MissedResponse handle(final TerminalProcessContext context, final MissedRequest request) {
            this.context = context;
            return response;
        }
    }
}
