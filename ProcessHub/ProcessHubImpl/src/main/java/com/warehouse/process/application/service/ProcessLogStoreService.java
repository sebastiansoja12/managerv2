package com.warehouse.process.application.service;

import java.util.function.Consumer;
import java.util.function.Function;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.domain.event.ProcessCreated;
import com.warehouse.process.domain.event.ProcessEvent;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

@Transactional(propagation = Propagation.REQUIRES_NEW)
public class ProcessLogStoreService {

    private final ProcessRepository processRepository;
    private final DomainEventPublisher domainEventPublisher;

    public ProcessLogStoreService(final ProcessRepository processRepository,
                                  final DomainEventPublisher domainEventPublisher) {
        this.processRepository = processRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    public void create(final ProcessLog processLog) {
        final ProcessLogSnapshot snapshot = processLog.snapshot();
        this.processRepository.save(processLog);
        this.domainEventPublisher.publish(new ProcessCreated(snapshot, snapshot.createdAt()));
    }

    public void change(final ProcessId processId,
                       final Consumer<ProcessLog> change,
                       final Function<ProcessLog, ProcessEvent> event) {
        this.processRepository.findByIdForUpdate(processId).ifPresent(processLog -> {
            change.accept(processLog);
            this.processRepository.save(processLog);
            this.domainEventPublisher.publish(event.apply(processLog));
        });
    }
}
