package com.warehouse.logistics.infrastructure.adapter.primary;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import com.warehouse.commonassets.validator.DeviceAccessValidator;
import com.warehouse.logistics.configuration.LogisticsSoapWebServiceConfiguration;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.AcceptHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.CollectHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.HandoverHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.MissedHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.OutForDeliveryHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.PalletScanHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.PalletUnloadHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.RejectHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.handler.ReturnHandler;
import com.warehouse.terminal.jaxb.AcceptRequest;
import com.warehouse.terminal.jaxb.AcceptResponse;
import com.warehouse.terminal.jaxb.CollectRequest;
import com.warehouse.terminal.jaxb.CollectResponse;
import com.warehouse.terminal.jaxb.HandoverRequest;
import com.warehouse.terminal.jaxb.HandoverResponse;
import com.warehouse.terminal.jaxb.MissedRequest;
import com.warehouse.terminal.jaxb.MissedResponse;
import com.warehouse.terminal.jaxb.OutForDeliveryRequest;
import com.warehouse.terminal.jaxb.OutForDeliveryResponse;
import com.warehouse.terminal.jaxb.PalletScanRequest;
import com.warehouse.terminal.jaxb.PalletScanResponse;
import com.warehouse.terminal.jaxb.PalletUnloadRequest;
import com.warehouse.terminal.jaxb.PalletUnloadResponse;
import com.warehouse.terminal.jaxb.RejectRequest;
import com.warehouse.terminal.jaxb.RejectResponse;
import com.warehouse.terminal.jaxb.ReturnRequest;
import com.warehouse.terminal.jaxb.ReturnResponse;

@Endpoint
public class TerminalEndpoint {

    private final TerminalProcessExecutor terminalProcessExecutor;

    private final AcceptHandler acceptHandler;

    private final CollectHandler collectHandler;

    private final HandoverHandler handoverHandler;

    private final OutForDeliveryHandler outForDeliveryHandler;

    private final PalletScanHandler palletScanHandler;

    private final PalletUnloadHandler palletUnloadHandler;

    private final RejectHandler rejectHandler;

    private final ReturnHandler returnHandler;

    private final MissedHandler missedHandler;

    public TerminalEndpoint(final TerminalProcessExecutor terminalProcessExecutor,
                            final AcceptHandler acceptHandler,
                            final CollectHandler collectHandler,
                            final HandoverHandler handoverHandler,
                            final OutForDeliveryHandler outForDeliveryHandler,
                            final PalletScanHandler palletScanHandler,
                            final PalletUnloadHandler palletUnloadHandler,
                            final RejectHandler rejectHandler,
                            final ReturnHandler returnHandler,
                            final MissedHandler missedHandler) {
        this.terminalProcessExecutor = terminalProcessExecutor;
        this.acceptHandler = acceptHandler;
        this.collectHandler = collectHandler;
        this.handoverHandler = handoverHandler;
        this.outForDeliveryHandler = outForDeliveryHandler;
        this.palletScanHandler = palletScanHandler;
        this.palletUnloadHandler = palletUnloadHandler;
        this.rejectHandler = rejectHandler;
        this.returnHandler = returnHandler;
        this.missedHandler = missedHandler;
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "AcceptRequest")
    @ResponsePayload
    public AcceptResponse processAcceptRequest(@RequestPayload final AcceptRequest request) {
        return terminalProcessExecutor.execute(request, acceptHandler);
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "CollectRequest")
    @ResponsePayload
    public CollectResponse processCollectRequest(@RequestPayload final CollectRequest request) {
        return terminalProcessExecutor.execute(request, collectHandler);
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "HandoverRequest")
    @ResponsePayload
    public HandoverResponse processHandoverRequest(@RequestPayload final HandoverRequest request) {
        return terminalProcessExecutor.execute(request, handoverHandler);
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "OutForDeliveryRequest")
    @ResponsePayload
    public OutForDeliveryResponse processOutForDeliveryRequest(@RequestPayload final OutForDeliveryRequest request) {
        return terminalProcessExecutor.execute(request, outForDeliveryHandler);
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "PalletScanRequest")
    @ResponsePayload
    public PalletScanResponse processPalletScanRequest(@RequestPayload final PalletScanRequest request) {
        return terminalProcessExecutor.execute(request, palletScanHandler);
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "PalletUnloadRequest")
    @ResponsePayload
    public PalletUnloadResponse processPalletUnloadRequest(@RequestPayload final PalletUnloadRequest request) {
        return terminalProcessExecutor.execute(request, palletUnloadHandler);
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "RejectRequest")
    @ResponsePayload
    public RejectResponse processRejectRequest(@RequestPayload final RejectRequest request) {
        return terminalProcessExecutor.execute(request, rejectHandler);
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "ReturnRequest")
    @ResponsePayload
    public ReturnResponse processReturnRequest(@RequestPayload final ReturnRequest request) {
        return terminalProcessExecutor.execute(request, returnHandler);
    }

    @DeviceAccessValidator
    @PayloadRoot(namespace = LogisticsSoapWebServiceConfiguration.TERMINAL_NAMESPACE, localPart = "MissedRequest")
    @ResponsePayload
    public MissedResponse processMissedRequest(@RequestPayload final MissedRequest request) {
        return terminalProcessExecutor.execute(request, missedHandler);
    }
}
