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

import com.warehouse.commonassets.enumeration.ContentFormat;
import com.warehouse.commonassets.enumeration.ExchangeOutcome;
import com.warehouse.commonassets.enumeration.ExchangeType;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.CommunicationLogId;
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
        processLog.registerDeviceValidation(new DeviceValidation(new DeviceId("TL:1"),
                new ServiceExchange(ServiceType.TERMINAL, ServiceType.DELIVERY_OPERATION, ProcessType.COLLECT,
                        "valid-request", "valid-response", null, null, null, null, null)), validator, LATER);
        processLog.registerShipmentAcceptance(new ServiceExchange(ServiceType.LOGISTICS_ORCHESTRATOR,
                ServiceType.SHIPMENT_MANAGEMENT, ProcessType.ACCEPT, "comm-request", "comm-response", null, null,
                null, null, null), validator, LATER);

        assertThat(processLog.snapshot().communicationLogs())
                .extracting(CommunicationLogState::exchangeType, CommunicationLogState::request,
                        CommunicationLogState::sourceService, CommunicationLogState::targetService,
                        CommunicationLogState::outcome)
                .containsExactly(
                        tuple(ExchangeType.SHIPMENT_UPDATE, "update-request", ServiceType.SHIPMENT_MANAGEMENT,
                                ServiceType.ROUTE_LOGGER, ExchangeOutcome.SUCCESS),
                        tuple(ExchangeType.SHIPMENT_REJECTION, "reject-request", ServiceType.DELIVERY_OPERATION,
                                ServiceType.SHIPMENT_MANAGEMENT, ExchangeOutcome.FAILURE),
                        tuple(ExchangeType.DEVICE_VALIDATION, "valid-request", ServiceType.TERMINAL,
                                ServiceType.DELIVERY_OPERATION, ExchangeOutcome.SUCCESS),
                        tuple(ExchangeType.SHIPMENT_ACCEPTANCE, "comm-request", ServiceType.LOGISTICS_ORCHESTRATOR,
                                ServiceType.SHIPMENT_MANAGEMENT, ExchangeOutcome.SUCCESS));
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

    @Test
    void shouldUpdateCommunicationLogWithLateResult() {
        final ProcessLog processLog = processLog();
        processLog.registerShipmentRejection(shipmentRejected("<reject/>", null, null), USER_ID, CREATED_AT);
        final CommunicationLogState registered = processLog.snapshot().communicationLogs().getFirst();
        final UserId updater = new UserId(9L);

        processLog.updateCommunicationLog(registered.communicationLogId(), new ServiceExchange(
                ServiceType.DELIVERY_OPERATION, ServiceType.SHIPMENT_MANAGEMENT, ProcessType.REJECT, null,
                "{\"rejected\":false}", "Shipment already delivered", ProblemCode.SHIPMENT_NOT_FOUND, null,
                CREATED_AT.plusSeconds(3), null), updater, LATER);

        final CommunicationLogState updated = processLog.snapshot().communicationLogs().getFirst();
        assertThat(updated.request()).isEqualTo("<reject/>");
        assertThat(updated.response()).isEqualTo("{\"rejected\":false}");
        assertThat(updated.contentFormat()).isEqualTo(ContentFormat.XML);
        assertThat(updated.outcome()).isEqualTo(ExchangeOutcome.FAILURE);
        assertThat(updated.problemCode()).isEqualTo(ProblemCode.SHIPMENT_NOT_FOUND);
        assertThat(updated.startedAt()).isEqualTo(CREATED_AT);
        assertThat(updated.finishedAt()).isEqualTo(CREATED_AT.plusSeconds(3));
        assertThat(updated.createdBy()).isEqualTo(USER_ID);
        assertThat(updated.createdAt()).isEqualTo(CREATED_AT);
        assertThat(updated.updatedBy()).isEqualTo(updater);
        assertThat(updated.updatedAt()).isEqualTo(LATER);
        assertThat(processLog.modifiedAt()).isEqualTo(LATER);
    }

    @Test
    void shouldRefuseToUpdateUnknownCommunicationLog() {
        final ProcessLog processLog = processLog();
        final CommunicationLogId unknown = new CommunicationLogId(404L);

        assertThatThrownBy(() -> processLog.updateCommunicationLog(unknown,
                shipmentRejected("request", "response", null), USER_ID, LATER))
                .isInstanceOf(ProcessLogModificationException.class)
                .hasMessageContaining("404");
    }

    @Test
    void shouldTakeNewerVersionOfCommunicationLogWhenMergingInFlightChanges() {
        final ProcessLog inFlight = processLog();
        inFlight.registerShipmentRejection(shipmentRejected("request", null, null), USER_ID, CREATED_AT);
        final ProcessLog stored = ProcessLog.rehydrate(inFlight.state());
        final CommunicationLogState registered = inFlight.snapshot().communicationLogs().getFirst();
        inFlight.updateCommunicationLog(registered.communicationLogId(),
                shipmentRejected("request", "late-response", null), USER_ID, LATER);

        stored.mergeInFlightChanges(inFlight);

        assertThat(stored.snapshot().communicationLogs())
                .extracting(CommunicationLogState::response, CommunicationLogState::updatedAt)
                .containsExactly(tuple("late-response", LATER));
    }

    @Test
    void shouldKeepStoredCommunicationLogWhenInFlightVersionIsOlder() {
        final ProcessLog inFlight = processLog();
        inFlight.registerShipmentRejection(shipmentRejected("request", null, null), USER_ID, CREATED_AT);
        final ProcessLog stored = ProcessLog.rehydrate(inFlight.state());
        final CommunicationLogState registered = stored.snapshot().communicationLogs().getFirst();
        stored.updateCommunicationLog(registered.communicationLogId(),
                shipmentRejected("request", "stored-response", null), USER_ID, LATER);

        stored.mergeInFlightChanges(inFlight);

        assertThat(stored.snapshot().communicationLogs())
                .extracting(CommunicationLogState::response)
                .containsExactly("stored-response");
    }
}
