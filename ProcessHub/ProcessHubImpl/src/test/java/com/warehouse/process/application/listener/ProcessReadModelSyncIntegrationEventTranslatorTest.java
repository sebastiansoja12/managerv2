package com.warehouse.process.application.listener;

import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.finishedProcessLog;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.eventoutbox.publication.IntegrationEventTranslationRegistry;
import com.warehouse.process.api.event.ProcessReadModelChanged;
import com.warehouse.process.domain.event.ProcessCreated;
import com.warehouse.process.domain.event.ProcessDeliveryCollected;
import com.warehouse.process.domain.event.ProcessDeliveryCompleted;
import com.warehouse.process.domain.event.ProcessDeliveryMissed;
import com.warehouse.process.domain.event.ProcessDeliveryRejected;
import com.warehouse.process.domain.event.ProcessDeliveryReturned;
import com.warehouse.process.domain.event.ProcessDeviceValidated;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.event.ProcessHandoverTokenVerified;
import com.warehouse.process.domain.event.ProcessPalletScanned;
import com.warehouse.process.domain.event.ProcessPalletUnloaded;
import com.warehouse.process.domain.event.ProcessResponseChanged;
import com.warehouse.process.domain.event.ProcessReturnTokenRedeemed;
import com.warehouse.process.domain.event.ProcessReturnTokenValidated;
import com.warehouse.process.domain.event.ProcessShipmentAccepted;
import com.warehouse.process.domain.event.ProcessShipmentCollected;
import com.warehouse.process.domain.event.ProcessShipmentHandedOver;
import com.warehouse.process.domain.event.ProcessShipmentHandoverRejected;
import com.warehouse.process.domain.event.ProcessShipmentRejected;
import com.warehouse.process.domain.event.ProcessShipmentReturned;
import com.warehouse.process.domain.event.ProcessShipmentSentOutForDelivery;
import com.warehouse.process.domain.event.ProcessShipmentUpdated;
import com.warehouse.process.domain.event.ProcessSupplierAssigned;
import com.warehouse.process.domain.event.ProcessTenantConfigurationRetrieved;
import com.warehouse.process.domain.event.ProcessShipmentIdentified;
import com.warehouse.process.domain.event.ProcessDeliveryAttemptNotified;
import com.warehouse.process.domain.event.ProcessDeliveryInstructionRetrieved;
import com.warehouse.process.domain.event.ProcessSupplierConfigurationRetrieved;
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
        final ProcessReadModelChanged changed = translator.translate(new ProcessResponseChanged(snapshot, "response", CREATED_AT));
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
                jsonMapper.writeValueAsString(translator.translate(new ProcessResponseChanged(snapshot, "response", CREATED_AT))),
                ProcessReadModelChanged.class);

        assertThat(ProcessReadModelSnapshotMapper.map(deserialized.snapshot())).isEqualTo(snapshot);
    }

    @Test
    void shouldTranslateEveryBusinessEventToSingleReadModelChange() {
        final ProcessLogSnapshot snapshot = finishedProcessLog().snapshot();
        final IntegrationEventTranslationRegistry registry = new IntegrationEventTranslationRegistry();
        registry.postProcessAfterInitialization(translator, "translator");

        List.of(new ProcessCreated(snapshot, CREATED_AT),
                new ProcessResponseChanged(snapshot, "response", CREATED_AT),
                new ProcessShipmentUpdated(snapshot, null, CREATED_AT),
                new ProcessShipmentRejected(snapshot, null, CREATED_AT),
                new ProcessShipmentReturned(snapshot, null, CREATED_AT),
                new ProcessDeviceValidated(snapshot, null, CREATED_AT),
                new ProcessPalletScanned(snapshot, null, CREATED_AT),
                new ProcessPalletUnloaded(snapshot, null, CREATED_AT),
                new ProcessDeliveryReturned(snapshot, null, CREATED_AT),
                new ProcessDeliveryRejected(snapshot, null, CREATED_AT),
                new ProcessDeliveryMissed(snapshot, null, CREATED_AT),
                new ProcessDeliveryCollected(snapshot, null, CREATED_AT),
                new ProcessDeliveryCompleted(snapshot, null, CREATED_AT),
                new ProcessSupplierAssigned(snapshot, null, CREATED_AT),
                new ProcessSupplierConfigurationRetrieved(snapshot, null, CREATED_AT),
                new ProcessTenantConfigurationRetrieved(snapshot, null, CREATED_AT),
                new ProcessShipmentIdentified(snapshot, null, CREATED_AT),
                new ProcessDeliveryInstructionRetrieved(snapshot, null, CREATED_AT),
                new ProcessDeliveryAttemptNotified(snapshot, null, CREATED_AT),
                new ProcessShipmentAccepted(snapshot, null, CREATED_AT),
                new ProcessShipmentSentOutForDelivery(snapshot, null, CREATED_AT),
                new ProcessShipmentCollected(snapshot, null, CREATED_AT),
                new ProcessShipmentHandedOver(snapshot, null, CREATED_AT),
                new ProcessShipmentHandoverRejected(snapshot, null, CREATED_AT),
                new ProcessHandoverTokenVerified(snapshot, null, CREATED_AT),
                new ProcessReturnTokenValidated(snapshot, null, CREATED_AT),
                new ProcessReturnTokenRedeemed(snapshot, null, CREATED_AT),
                new ProcessFinished(snapshot, CREATED_AT)).forEach(event ->
                assertThat(registry.translate(event)).hasSize(1).first().isInstanceOf(ProcessReadModelChanged.class));
    }
}
