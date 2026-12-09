package com.warehouse.logistics.infrastructure.adapter.primary.handler;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.logistics.application.port.primary.PalletScanPort;
import com.warehouse.logistics.application.port.primary.result.PalletScanOutcome;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessHandler;
import com.warehouse.logistics.infrastructure.adapter.primary.mapper.PalletScanMapper;
import com.warehouse.terminal.jaxb.PalletScanRequest;
import com.warehouse.terminal.jaxb.PalletScanResponse;

public class PalletScanHandler implements TerminalProcessHandler<PalletScanRequest, PalletScanResponse> {

    private final PalletScanPort palletScanPort;

    private final PalletScanMapper palletScanMapper;

    private final ShipmentTrackingNumberResolver shipmentTrackingNumberResolver;

    public PalletScanHandler(final PalletScanPort palletScanPort, final PalletScanMapper palletScanMapper,
                             final ShipmentTrackingNumberResolver shipmentTrackingNumberResolver) {
        this.palletScanPort = palletScanPort;
        this.palletScanMapper = palletScanMapper;
        this.shipmentTrackingNumberResolver = shipmentTrackingNumberResolver;
    }

    @Override
    public ProcessType processType() {
        return ProcessType.PALLET_SCAN;
    }

    @Override
    public PalletScanResponse handle(final TerminalProcessContext context, final PalletScanRequest request) {
        final PalletScanOutcome outcome = palletScanPort.scan(palletScanMapper.map(context.processId(), request));
        return palletScanMapper.map(context.processId(), outcome, shipmentTrackingNumberResolver);
    }
}
