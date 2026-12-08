package com.warehouse.process.application.listener;

import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.finishedProcessLog;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.warehouse.process.api.event.ProcessReadModelChanged;
import com.warehouse.process.domain.event.ProcessChanged;
import com.warehouse.process.domain.event.ProcessCreated;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.infrastructure.adapter.primary.mapper.ProcessReadModelSnapshotMapper;

import tools.jackson.databind.json.JsonMapper;

class ProcessReadModelSyncIntegrationEventTranslatorTest {

    private final ProcessReadModelSyncIntegrationEventTranslator translator =
            new ProcessReadModelSyncIntegrationEventTranslator();

    @Test
    void shouldCarryWholeSnapshotOfEveryProcessEventKeyedByProcess() {
        final ProcessLogSnapshot snapshot = finishedProcessLog().snapshot();

        final ProcessReadModelChanged created = translator.translate(new ProcessCreated(snapshot, CREATED_AT));
        final ProcessReadModelChanged changed = translator.translate(new ProcessChanged(snapshot, CREATED_AT));
        final ProcessReadModelChanged finished = translator.translate(new ProcessFinished(snapshot, CREATED_AT));

        assertThat(ProcessReadModelSnapshotMapper.map(created.snapshot())).isEqualTo(snapshot);
        assertThat(ProcessReadModelSnapshotMapper.map(changed.snapshot())).isEqualTo(snapshot);
        assertThat(ProcessReadModelSnapshotMapper.map(finished.snapshot())).isEqualTo(snapshot);
        assertThat(finished.eventKey()).isEqualTo(snapshot.processId().value().toString());
        assertThat(finished.timestamp()).isEqualTo(CREATED_AT);
    }

    @Test
    void shouldKeepSnapshotThroughJsonSerialization() {
        final ProcessLogSnapshot snapshot = finishedProcessLog().snapshot();
        final JsonMapper jsonMapper = JsonMapper.builder().build();

        final ProcessReadModelChanged deserialized = jsonMapper.readValue(
                jsonMapper.writeValueAsString(translator.translate(new ProcessChanged(snapshot, CREATED_AT))),
                ProcessReadModelChanged.class);

        assertThat(ProcessReadModelSnapshotMapper.map(deserialized.snapshot())).isEqualTo(snapshot);
    }
}
