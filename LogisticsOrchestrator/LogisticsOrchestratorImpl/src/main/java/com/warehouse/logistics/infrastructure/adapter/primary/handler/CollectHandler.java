package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.ShipmentCollectPort;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectResult;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.CollectMapper;
import com.warehouse.terminal.jaxb.CollectRequest;
import com.warehouse.terminal.jaxb.CollectResponse;

public class CollectHandler implements TerminalProcessHandler<CollectRequest, CollectResponse> {

    private final ShipmentCollectPort shipmentCollectPort;

    private final CollectMapper collectMapper;

    public CollectHandler(final ShipmentCollectPort shipmentCollectPort, final CollectMapper collectMapper) {
        this.shipmentCollectPort = shipmentCollectPort;
        this.collectMapper = collectMapper;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.COLLECT;
    }

    @Override
    public CollectResponse handle(final TerminalProcessContext context, final CollectRequest request) {
        final ShipmentCollectResult result = shipmentCollectPort.collect(collectMapper.map(context.processId(), request));
        return collectMapper.map(context.processId(), result);
    }
}
