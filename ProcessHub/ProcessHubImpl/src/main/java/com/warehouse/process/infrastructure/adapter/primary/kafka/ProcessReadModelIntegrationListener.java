package com.warehouse.process.infrastructure.adapter.primary.kafka;

import org.springframework.stereotype.Component;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.process.api.event.ProcessReadModelChanged;
import com.warehouse.process.application.port.primary.ProcessReadModelSyncPort;
import com.warehouse.process.infrastructure.adapter.primary.mapper.ProcessReadModelSnapshotMapper;

@Component
public class ProcessReadModelIntegrationListener {

    private final ProcessReadModelSyncPort processReadModelSyncPort;

    public ProcessReadModelIntegrationListener(final ProcessReadModelSyncPort processReadModelSyncPort) {
        this.processReadModelSyncPort = processReadModelSyncPort;
    }

    @IntegrationEventListener(group = "process-hub")
    public void handle(final ProcessReadModelChanged event) {
        this.processReadModelSyncPort.syncReadModel(ProcessReadModelSnapshotMapper.map(event.snapshot()));
    }
}
