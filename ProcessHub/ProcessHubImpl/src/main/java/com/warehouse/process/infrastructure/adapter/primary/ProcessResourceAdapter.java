package com.warehouse.process.infrastructure.adapter.primary;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.ProcessHubApiService;
import com.warehouse.process.application.port.primary.ProcessPort;
import com.warehouse.process.application.port.primary.ProcessQueryPort;
import com.warehouse.process.infrastructure.adapter.primary.mapper.RequestMapper;
import com.warehouse.process.infrastructure.adapter.primary.mapper.ResponseMapper;
import com.warehouse.process.infrastructure.dto.InitializeProcessRequestDto;
import com.warehouse.process.infrastructure.dto.ProcessDetailsDto;
import com.warehouse.process.infrastructure.dto.ProcessIdDto;

public class ProcessResourceAdapter implements ProcessHubApiService {

    private final ProcessPort processPort;

    private final ProcessQueryPort processQueryPort;

    private final CurrentOperatorService currentOperatorService;

    public ProcessResourceAdapter(final ProcessPort processPort,
                                  final ProcessQueryPort processQueryPort,
                                  final CurrentOperatorService currentOperatorService) {
        this.processPort = processPort;
        this.processQueryPort = processQueryPort;
        this.currentOperatorService = currentOperatorService;
    }

    @Override
    public ProcessIdDto initialize(final InitializeProcessRequestDto request) {
        final ProcessId processId = this.processPort.initialize(
                RequestMapper.map(request, this.currentOperatorService.getCurrentOperatorId()));
        return ResponseMapper.map(processId);
    }

    @Override
    public ProcessDetailsDto getProcess(final ProcessIdDto processId) {
        return ResponseMapper.map(this.processQueryPort.findById(new ProcessId(processId.value())));
    }
}
