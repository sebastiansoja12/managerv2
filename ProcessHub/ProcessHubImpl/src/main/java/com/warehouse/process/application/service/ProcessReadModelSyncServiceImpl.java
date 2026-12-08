package com.warehouse.process.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import com.warehouse.process.application.port.primary.ProcessReadModelSyncPort;
import com.warehouse.process.application.port.secondary.ProcessReadModelRepository;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public class ProcessReadModelSyncServiceImpl implements ProcessReadModelSyncPort {

    private static final Logger log = LoggerFactory.getLogger(ProcessReadModelSyncServiceImpl.class);

    private final ProcessReadModelRepository readModelRepository;

    public ProcessReadModelSyncServiceImpl(final ProcessReadModelRepository readModelRepository) {
        this.readModelRepository = readModelRepository;
    }

    @Transactional
    @Override
    public void syncReadModel(final ProcessLogSnapshot snapshot) {
        if (this.readModelRepository.findModifiedAt(snapshot.processId())
                .filter(modifiedAt -> modifiedAt.isAfter(snapshot.modifiedAt()))
                .isPresent()) {
            log.debug("Skipping stale snapshot of process {} modified at {}", snapshot.processId(),
                    snapshot.modifiedAt());
            return;
        }
        this.readModelRepository.sync(snapshot);
    }
}
