package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.ShipmentOutForDeliveryPort;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryResult;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.OutForDeliveryMapper;
import com.warehouse.terminal.jaxb.OutForDeliveryRequest;
import com.warehouse.terminal.jaxb.OutForDeliveryResponse;

public class OutForDeliveryHandler implements TerminalProcessHandler<OutForDeliveryRequest, OutForDeliveryResponse> {

    private final ShipmentOutForDeliveryPort shipmentOutForDeliveryPort;

    private final OutForDeliveryMapper outForDeliveryMapper;

    public OutForDeliveryHandler(final ShipmentOutForDeliveryPort shipmentOutForDeliveryPort, final OutForDeliveryMapper outForDeliveryMapper) {
        this.shipmentOutForDeliveryPort = shipmentOutForDeliveryPort;
        this.outForDeliveryMapper = outForDeliveryMapper;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.OUT_FOR_DELIVERY;
    }

    @Override
    public OutForDeliveryResponse handle(final TerminalProcessContext context, final OutForDeliveryRequest request) {
        final ShipmentOutForDeliveryResult result = shipmentOutForDeliveryPort.sendOutForDelivery(outForDeliveryMapper.map(context.processId(), request));
        return outForDeliveryMapper.map(context.processId(), result);
    }
}
