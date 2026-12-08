package com.warehouse.process.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.process.ProcessHubTestFixtures;
import com.warehouse.process.application.port.primary.ProcessPort;
import com.warehouse.process.application.port.primary.ProcessQueryPort;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.infrastructure.dto.ProcessDetailsDto;
import com.warehouse.process.infrastructure.dto.ProcessIdDto;
import com.warehouse.process.infrastructure.dto.ProcessStatusDto;

class ProcessResourceAdapterTest {

    private final ProcessQueryPort processQueryPort = mock(ProcessQueryPort.class);

    private final ProcessResourceAdapter adapter = new ProcessResourceAdapter(mock(ProcessPort.class),
            processQueryPort, mock(CurrentOperatorService.class));

    @Test
    void shouldReturnProcessDetailsWithoutRequestPayloads() {
        final ProcessLog processLog = ProcessHubTestFixtures.finishedProcessLog();
        when(processQueryPort.findById(processLog.processId())).thenReturn(processLog.snapshot());

        final ProcessDetailsDto process = adapter.getProcess(new ProcessIdDto(processLog.processId().value()));

        assertThat(process.processId().value()).isEqualTo(processLog.processId().value());
        assertThat(process.status()).isEqualTo(ProcessStatusDto.SUCCESS);
        assertThat(process.deviceId().value()).isEqualTo("TL:test-device-01");
        assertThat(process.userId().value()).isEqualTo(100L);
        assertThat(process.steps()).hasSize(1);
        assertThat(process.steps().get(0).processType()).isEqualTo(ProcessType.REJECT);
        assertThat(process.toString()).doesNotContain("reject-request", "initial-request");
    }

    @Test
    void shouldReturnProcessWithoutStepsWhenNothingWasCommunicated() {
        final ProcessLog processLog = ProcessHubTestFixtures.processLog();
        when(processQueryPort.findById(processLog.processId())).thenReturn(processLog.snapshot());

        final ProcessDetailsDto process = adapter.getProcess(new ProcessIdDto(processLog.processId().value()));

        assertThat(process.createdAt()).isEqualTo(ProcessHubTestFixtures.CREATED_AT);
        assertThat(process.status()).isNull();
        assertThat(process.steps()).isEmpty();
    }
}
