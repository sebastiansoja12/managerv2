package com.warehouse.process.application.port.primary;

import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static com.warehouse.process.ProcessHubTestFixtures.processLog;
import static com.warehouse.process.ProcessHubTestFixtures.randomProcessId;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.process.application.port.primary.query.FindProcessLogsQuery;
import com.warehouse.process.application.port.primary.query.ProcessLogSortField;
import com.warehouse.process.application.port.primary.result.ProcessLogPage;
import com.warehouse.process.application.port.secondary.CurrentUserServicePort;
import com.warehouse.process.application.port.secondary.ProcessReadModelRepository;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.application.port.secondary.UserServicePort;
import com.warehouse.process.domain.exception.ProcessLogNotFoundException;
import com.warehouse.process.domain.model.ProcessLog;

class ProcessQueryPortImplTest {

    private static final FindProcessLogsQuery QUERY = new FindProcessLogsQuery(0, 20, ProcessLogSortField.CREATED_AT, false);

    private final ProcessRepository processRepository = mock(ProcessRepository.class);
    private final ProcessReadModelRepository readModelRepository = mock(ProcessReadModelRepository.class);
    private final CurrentUserServicePort currentUserServicePort = mock(CurrentUserServicePort.class);

    private final ProcessQueryPortImpl port = new ProcessQueryPortImpl(processRepository, readModelRepository,
            currentUserServicePort, mock(UserServicePort.class));

    @Test
    void shouldReadSingleProcessFromWriteModel() {
        final ProcessLog processLog = processLog();
        when(processRepository.findById(processLog.processId())).thenReturn(Optional.of(processLog));

        assertThat(port.findById(processLog.processId())).isEqualTo(processLog.snapshot());
        verify(processRepository, never()).findByIdForUser(any(), any());
    }

    @Test
    void shouldRestrictSingleProcessToSupplier() {
        final ProcessLog processLog = processLog();
        when(currentUserServicePort.findCurrentSupplierId()).thenReturn(Optional.of(USER_ID));
        when(processRepository.findByIdForUser(processLog.processId(), USER_ID)).thenReturn(Optional.of(processLog));

        assertThat(port.findById(processLog.processId()).processId()).isEqualTo(processLog.processId());
        verify(processRepository, never()).findById(any());
    }

    @Test
    void shouldFailWhenProcessIsMissing() {
        when(processRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> port.findById(randomProcessId())).isInstanceOf(ProcessLogNotFoundException.class);
    }

    @Test
    void shouldReadListFromReadModel() {
        final ProcessLogPage page = new ProcessLogPage(List.of(), 0, 20, 0);
        when(readModelRepository.findPage(QUERY)).thenReturn(page);

        assertThat(port.findAll(QUERY)).isSameAs(page);
        verify(readModelRepository, never()).findPageForUser(any(), any());
    }

    @Test
    void shouldRestrictListToSupplier() {
        final ProcessLogPage page = new ProcessLogPage(List.of(), 0, 20, 0);
        when(currentUserServicePort.findCurrentSupplierId()).thenReturn(Optional.of(USER_ID));
        when(readModelRepository.findPageForUser(QUERY, USER_ID)).thenReturn(page);

        assertThat(port.findAll(QUERY)).isSameAs(page);
    }
}
