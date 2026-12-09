package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.ShipmentReturnPort;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.ReturnMapper;
import com.warehouse.terminal.jaxb.ReturnRequest;
import com.warehouse.terminal.jaxb.ReturnResponse;

public class ReturnHandler implements TerminalProcessHandler<ReturnRequest, ReturnResponse> {

    private final ShipmentReturnPort shipmentReturnPort;

    private final ReturnMapper returnMapper;

    public ReturnHandler(final ShipmentReturnPort shipmentReturnPort, final ReturnMapper returnMapper) {
        this.shipmentReturnPort = shipmentReturnPort;
        this.returnMapper = returnMapper;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.RETURN;
    }

    @Override
    public ReturnResponse handle(final TerminalProcessContext context, final ReturnRequest request) {
        final ShipmentReturnResult result = shipmentReturnPort.returnShipments(returnMapper.map(context, request));
        return returnMapper.map(context, result);
    }
}
