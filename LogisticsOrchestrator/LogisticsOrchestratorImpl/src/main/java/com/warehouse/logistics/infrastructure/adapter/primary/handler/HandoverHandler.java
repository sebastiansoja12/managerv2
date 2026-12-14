package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.ShipmentHandoverPort;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.HandoverMapper;
import com.warehouse.terminal.jaxb.HandoverRequest;
import com.warehouse.terminal.jaxb.HandoverResponse;

public class HandoverHandler implements TerminalProcessHandler<HandoverRequest, HandoverResponse> {

    private final ShipmentHandoverPort shipmentHandoverPort;

    private final HandoverMapper handoverMapper;

    public HandoverHandler(final ShipmentHandoverPort shipmentHandoverPort, final HandoverMapper handoverMapper) {
        this.shipmentHandoverPort = shipmentHandoverPort;
        this.handoverMapper = handoverMapper;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.HANDOVER;
    }

    @Override
    public HandoverResponse handle(final TerminalProcessContext context, final HandoverRequest request) {
        final ShipmentHandoverResponse response = shipmentHandoverPort.handOver(handoverMapper.map(context.processId(), request));
        return handoverMapper.map(context.processId(), response);
    }
}
