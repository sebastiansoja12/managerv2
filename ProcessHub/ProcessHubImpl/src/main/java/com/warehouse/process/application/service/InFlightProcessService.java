package com.warehouse.process.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.application.port.secondary.OperatorContextPort;
import com.warehouse.process.domain.event.ProcessEvent;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.event.ProcessInterrupted;
import com.warehouse.process.domain.model.ProcessLog;

public class InFlightProcessService {

    private static final Logger log = LoggerFactory.getLogger(InFlightProcessService.class);

    private final ConcurrentMap<ProcessId, InFlightProcess> inFlightProcesses = new ConcurrentHashMap<>();
    private final ProcessLogStoreService processLogStoreService;
    private final OperatorContextPort operatorContextPort;
    private final Clock clock;

    public InFlightProcessService(final ProcessLogStoreService processLogStoreService,
                                  final OperatorContextPort operatorContextPort,
                                  final Clock clock) {
        this.processLogStoreService = processLogStoreService;
        this.operatorContextPort = operatorContextPort;
        this.clock = clock;
    }

    public void open(final ProcessLog processLog) {
        this.processLogStoreService.create(processLog);
        this.inFlightProcesses.put(processLog.processId(),
                new InFlightProcess(processLog, this.operatorContextPort.getCurrentOperatorId()));
    }

    public void change(final ProcessId processId,
                       final Consumer<ProcessLog> change,
                       final Function<ProcessLog, ProcessEvent> event) {
        final boolean changedInFlight = findInFlight(processId)
                .map(process -> process.change(change))
                .orElse(false);
        if (!changedInFlight) {
            this.processLogStoreService.change(processId, change, event);
        }
    }

    public void finish(final ProcessId processId,
                       final Consumer<ProcessLog> finish,
                       final Function<ProcessLog, ProcessEvent> event) {
        final boolean finishedInFlight = findInFlight(processId)
                .map(process -> store(process, finish, event))
                .orElse(false);
        if (!finishedInFlight) {
            this.processLogStoreService.change(processId, finish, event);
        }
    }

    public void storeUnchangedSince(final Instant threshold) {
        storeUnfinished(this.inFlightProcesses.values().stream()
                .filter(process -> process.isUnchangedSince(threshold))
                .toList());
    }

    public void storeAll() {
        storeUnfinished(List.copyOf(this.inFlightProcesses.values()));
    }

    private Optional<InFlightProcess> findInFlight(final ProcessId processId) {
        final OperatorId operatorId = this.operatorContextPort.getCurrentOperatorId();
        return Optional.ofNullable(this.inFlightProcesses.get(processId))
                .filter(process -> process.belongsTo(operatorId));
    }

    private void storeUnfinished(final List<InFlightProcess> processes) {
        for (final InFlightProcess process : processes) {
            try {
                this.operatorContextPort.runAs(process.operatorId(),
                        () -> store(process, processLog -> { }, this::interruptionEvent));
            } catch (final RuntimeException exception) {
                log.error("In-flight process {} was not stored and stays in memory", process.processId(), exception);
            }
        }
    }

    private boolean store(final InFlightProcess process,
                          final Consumer<ProcessLog> lastChange,
                          final Function<ProcessLog, ProcessEvent> event) {
        final boolean storedNow = process.store(inFlight -> {
            lastChange.accept(inFlight);
            this.processLogStoreService.change(inFlight.processId(),
                    processLog -> processLog.mergeInFlightChanges(inFlight), event);
        });
        this.inFlightProcesses.remove(process.processId(), process);
        return storedNow;
    }

    private ProcessEvent interruptionEvent(final ProcessLog processLog) {
        final Instant now = Instant.now(this.clock);
        return processLog.isFinished()
                ? new ProcessFinished(processLog.snapshot(), now)
                : new ProcessInterrupted(processLog.snapshot(), now);
    }
}
