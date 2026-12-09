package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.ShipmentAcceptPort;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResult;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.AcceptMapper;
import com.warehouse.terminal.jaxb.AcceptRequest;
import com.warehouse.terminal.jaxb.AcceptResponse;

public class AcceptHandler implements TerminalProcessHandler<AcceptRequest, AcceptResponse> {

    private final ShipmentAcceptPort shipmentAcceptPort;

    private final AcceptMapper acceptMapper;

    public AcceptHandler(final ShipmentAcceptPort shipmentAcceptPort, final AcceptMapper acceptMapper) {
        this.shipmentAcceptPort = shipmentAcceptPort;
        this.acceptMapper = acceptMapper;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.ACCEPT;
    }

    @Override
    public AcceptResponse handle(final TerminalProcessContext context, final AcceptRequest request) {
        final ShipmentAcceptResult result = shipmentAcceptPort.accept(acceptMapper.map(context.processId(), request));
        return acceptMapper.map(context.processId(), result);
    }
}
