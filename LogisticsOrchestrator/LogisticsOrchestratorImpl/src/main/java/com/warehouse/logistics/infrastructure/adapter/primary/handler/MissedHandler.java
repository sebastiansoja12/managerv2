package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.ShipmentMissedPort;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.MissedMapper;
import com.warehouse.terminal.jaxb.MissedRequest;
import com.warehouse.terminal.jaxb.MissedResponse;

public class MissedHandler implements TerminalProcessHandler<MissedRequest, MissedResponse> {

    private final ShipmentMissedPort shipmentMissedPort;

    private final MissedMapper missedMapper;

    public MissedHandler(final ShipmentMissedPort shipmentMissedPort, final MissedMapper missedMapper) {
        this.shipmentMissedPort = shipmentMissedPort;
        this.missedMapper = missedMapper;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.MISS;
    }

    @Override
    public MissedResponse handle(final TerminalProcessContext context, final MissedRequest request) {
        final ShipmentMissedResult result = shipmentMissedPort.reportMissed(missedMapper.map(context, request));
        return missedMapper.map(context, result);
    }
}
