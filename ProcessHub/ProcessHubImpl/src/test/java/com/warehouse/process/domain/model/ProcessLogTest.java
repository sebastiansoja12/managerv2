package com.warehouse.process.domain.model;

import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.clock;
import static com.warehouse.process.ProcessHubTestFixtures.deviceInformation;
import static com.warehouse.process.ProcessHubTestFixtures.processLog;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentRejected;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentUpdated;
import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.exception.ProcessLogModificationException;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.DeviceValidation;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ServiceExchange;

class ProcessLogTest {

    private static final Instant LATER = CREATED_AT.plusSeconds(5);

    @Test
    void shouldInitializeInProgressProcess() {
        final ProcessLog processLog = new ProcessLogFactory(clock()).initialize("request", deviceInformation(USER_ID));

        final ProcessLogSnapshot snapshot = processLog.snapshot();
        assertThat(snapshot.status()).isNull();
        assertThat(snapshot.createdAt()).isEqualTo(CREATED_AT);
        assertThat(snapshot.request()).isEqualTo("request");
        assertThat(processLog.state().version()).isNull();
    }

    @Test
    void shouldFinishOnlyOnce() {
        final ProcessLog processLog = processLog();

        processLog.finish(ProcessStatus.FAILURE, "boom", LATER);
        processLog.finish(ProcessStatus.SUCCESS, null, LATER.plusSeconds(1));

        assertThat(processLog.snapshot().status()).isEqualTo(ProcessStatus.FAILURE);
        assertThat(processLog.snapshot().faultDescription()).isEqualTo("boom");
        assertThat(processLog.snapshot().modifiedAt()).isEqualTo(LATER);
    }

    @Test
    void shouldRejectFinishingWithCreatedStatus() {
        final ProcessLog processLog = processLog();

        assertThatThrownBy(() -> processLog.finish(ProcessStatus.CREATED, null, LATER))
                .isInstanceOf(ProcessLogModificationException.class);
    }

    @Test
    void shouldRecordEachCommunicationAsSeparateLog() {
        final ProcessLog processLog = processLog();
        final UserId validator = new UserId(7L);

        processLog.registerShipmentUpdate(shipmentUpdated("update-request", "update-response"), LATER);
        processLog.registerShipmentRejection(shipmentRejected("reject-request", "reject-response", "fault"), new UserId(7L), LATER);
        processLog.registerDeviceValidation(new DeviceValidation(new DeviceId("TL:1"), ProcessType.COLLECT,
                ServiceType.TERMINAL, ServiceType.DELIVERY_OPERATION, "valid-request", "valid-response", null),
                validator, LATER);
        processLog.registerShipmentAcceptance(new ServiceExchange(ServiceType.LOGISTICS_ORCHESTRATOR,
                ServiceType.SHIPMENT_MANAGEMENT, ProcessType.ACCEPT, "comm-request", "comm-response", null),
                validator, LATER);

        assertThat(processLog.snapshot().communicationLogs())
                .extracting(CommunicationLogState::request, CommunicationLogState::sourceService,
                        CommunicationLogState::targetService)
                .containsExactly(
                        tuple("update-request", "SHIPMENT", "ROUTE"),
                        tuple("reject-request", "DELIVERY_OPERATION", "SHIPMENT_REJECTION"),
                        tuple("valid-request", "TERMINAL", "DELIVERY_OPERATION"),
                        tuple("comm-request", "LOGISTICS_ORCHESTRATOR", "SHIPMENT_MANAGEMENT"));
        assertThat(processLog.snapshot().communicationLogs().get(2).createdBy()).isEqualTo(validator);
        assertThat(processLog.snapshot().communicationLogs())
                .extracting(CommunicationLogState::communicationLogId)
                .doesNotHaveDuplicates();
    }

    @Test
    void shouldRehydrateFromState() {
        final ProcessLog processLog = processLog();
        processLog.registerShipmentRejection(shipmentRejected("reject-request", "reject-response", null), new UserId(7L), LATER);
        processLog.changeResponse("response", LATER);

        final ProcessLog rehydrated = ProcessLog.rehydrate(processLog.state());

        assertThat(rehydrated.state()).isEqualTo(processLog.state());
    }

    @Test
    void shouldAddOnlyMissingCommunicationLogsWhenMergingInFlightChanges() {
        final ProcessLog inFlight = processLog();
        inFlight.registerShipmentRejection(shipmentRejected("shared", "response", null), USER_ID, CREATED_AT);
        final ProcessLog stored = ProcessLog.rehydrate(inFlight.state());
        inFlight.registerShipmentRejection(shipmentRejected("local", "response", null), USER_ID, CREATED_AT);
        stored.registerShipmentRejection(shipmentRejected("remote", "response", null), USER_ID, CREATED_AT);

        stored.mergeInFlightChanges(inFlight);

        assertThat(stored.snapshot().communicationLogs())
                .extracting(CommunicationLogState::request)
                .containsExactly("shared", "remote", "local");
    }

    @Test
    void shouldTakeResponseAndOutcomeOfInFlightProcess() {
        final ProcessLog inFlight = processLog();
        final ProcessLog stored = ProcessLog.rehydrate(inFlight.state());
        inFlight.changeResponse("response", CREATED_AT.plusSeconds(1));
        inFlight.finish(ProcessStatus.FAILURE, "fault", CREATED_AT.plusSeconds(2));

        stored.mergeInFlightChanges(inFlight);

        assertThat(stored.snapshot().response()).isEqualTo("response");
        assertThat(stored.snapshot().status()).isEqualTo(ProcessStatus.FAILURE);
        assertThat(stored.snapshot().faultDescription()).isEqualTo("fault");
        assertThat(stored.modifiedAt()).isEqualTo(CREATED_AT.plusSeconds(2));
    }

    @Test
    void shouldKeepStoredResponseOutcomeAndLaterModificationWhenMergingOlderInFlightProcess() {
        final ProcessLog inFlight = processLog();
        final ProcessLog stored = ProcessLog.rehydrate(inFlight.state());
        stored.changeResponse("stored", CREATED_AT.plusSeconds(1));
        stored.finish(ProcessStatus.SUCCESS, null, CREATED_AT.plusSeconds(5));
        inFlight.finish(ProcessStatus.FAILURE, "fault", CREATED_AT.plusSeconds(2));

        stored.mergeInFlightChanges(inFlight);

        assertThat(stored.snapshot().response()).isEqualTo("stored");
        assertThat(stored.snapshot().status()).isEqualTo(ProcessStatus.SUCCESS);
        assertThat(stored.snapshot().faultDescription()).isNull();
        assertThat(stored.modifiedAt()).isEqualTo(CREATED_AT.plusSeconds(5));
    }
}
