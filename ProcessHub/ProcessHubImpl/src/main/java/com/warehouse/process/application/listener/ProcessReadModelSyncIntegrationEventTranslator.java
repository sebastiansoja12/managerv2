package com.warehouse.process.application.listener;

import org.springframework.stereotype.Component;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.process.api.event.ProcessReadModelChanged;
import com.warehouse.process.domain.event.ProcessChanged;
import com.warehouse.process.domain.event.ProcessCreated;
import com.warehouse.process.domain.event.ProcessFinished;

@Component
public class ProcessReadModelSyncIntegrationEventTranslator {

    @IntegrationEventTranslation
    public ProcessReadModelChanged translate(final ProcessCreated event) {
        return new ProcessReadModelChanged(ProcessReadModelDataMapper.map(event.getSnapshot()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public ProcessReadModelChanged translate(final ProcessChanged event) {
        return new ProcessReadModelChanged(ProcessReadModelDataMapper.map(event.getSnapshot()), event.getTimestamp());
    }

    @IntegrationEventTranslation
    public ProcessReadModelChanged translate(final ProcessFinished event) {
        return new ProcessReadModelChanged(ProcessReadModelDataMapper.map(event.getSnapshot()), event.getTimestamp());
    }
}
