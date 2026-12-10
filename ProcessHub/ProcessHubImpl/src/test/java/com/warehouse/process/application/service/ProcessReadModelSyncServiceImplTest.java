package com.warehouse.process.application.service;

import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.finishedProcessLog;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.process.application.port.secondary.ProcessReadModelRepository;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

class ProcessReadModelSyncServiceImplTest {

    private final ProcessReadModelRepository readModelRepository = mock(ProcessReadModelRepository.class);

    private final ProcessReadModelSyncServiceImpl service = new ProcessReadModelSyncServiceImpl(readModelRepository);

    @Test
    void shouldSyncNewReadModelFromSnapshot() {
        final ProcessLogSnapshot snapshot = finishedProcessLog().snapshot();
        when(readModelRepository.findModifiedAt(snapshot.processId())).thenReturn(Optional.empty());

        service.syncReadModel(snapshot);

        verify(readModelRepository).sync(snapshot);
    }

    @Test
    void shouldReplaceOlderReadModelWithSnapshot() {
        final ProcessLogSnapshot snapshot = finishedProcessLog().snapshot();
        when(readModelRepository.findModifiedAt(snapshot.processId())).thenReturn(Optional.of(CREATED_AT));

        service.syncReadModel(snapshot);

        verify(readModelRepository).sync(snapshot);
    }

    @Test
    void shouldSkipSnapshotOlderThanReadModel() {
        final ProcessLogSnapshot snapshot = finishedProcessLog().snapshot();
        when(readModelRepository.findModifiedAt(snapshot.processId()))
                .thenReturn(Optional.of(snapshot.modifiedAt().plusSeconds(1)));

        service.syncReadModel(snapshot);

        verify(readModelRepository, never()).sync(any());
    }
}
