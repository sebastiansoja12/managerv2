package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.ShipmentRejectPort;
import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.RejectMapper;
import com.warehouse.terminal.jaxb.RejectRequest;
import com.warehouse.terminal.jaxb.RejectResponse;

public class RejectHandler implements TerminalProcessHandler<RejectRequest, RejectResponse> {

    private final ShipmentRejectPort shipmentRejectPort;

    private final RejectMapper rejectMapper;

    public RejectHandler(final ShipmentRejectPort shipmentRejectPort, final RejectMapper rejectMapper) {
        this.shipmentRejectPort = shipmentRejectPort;
        this.rejectMapper = rejectMapper;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.REJECT;
    }

    @Override
    public RejectResponse handle(final TerminalProcessContext context, final RejectRequest request) {
        final DeliveryRejectRequest deliveryRejectRequest = rejectMapper.map(context, request);
        final DeliveryRejectResponse result = shipmentRejectPort.reject(deliveryRejectRequest);
        return rejectMapper.map(context, result);
    }
}
