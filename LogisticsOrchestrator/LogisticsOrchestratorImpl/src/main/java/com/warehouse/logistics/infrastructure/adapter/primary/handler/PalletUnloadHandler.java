package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.PalletScanPort;
import com.warehouse.logistics.application.port.primary.result.PalletUnloadOutcome;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.PalletScanMapper;
import com.warehouse.terminal.jaxb.PalletUnloadRequest;
import com.warehouse.terminal.jaxb.PalletUnloadResponse;

public class PalletUnloadHandler implements TerminalProcessHandler<PalletUnloadRequest, PalletUnloadResponse> {

    private final PalletScanPort palletScanPort;

    private final PalletScanMapper palletScanMapper;

    private final ShipmentTrackingNumberResolver shipmentTrackingNumberResolver;

    public PalletUnloadHandler(final PalletScanPort palletScanPort, final PalletScanMapper palletScanMapper,
                             final ShipmentTrackingNumberResolver shipmentTrackingNumberResolver) {
        this.palletScanPort = palletScanPort;
        this.palletScanMapper = palletScanMapper;
        this.shipmentTrackingNumberResolver = shipmentTrackingNumberResolver;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.PALLET_UNLOAD;
    }

    @Override
    public PalletUnloadResponse handle(final TerminalProcessContext context, final PalletUnloadRequest request) {
        final PalletUnloadOutcome outcome = palletScanPort.unload(palletScanMapper.map(context.processId(), request));
        return palletScanMapper.map(context.processId(), outcome, shipmentTrackingNumberResolver);
    }
}
