package com.warehouse.process.infrastructure.adapter.primary;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.ProcessHubApiService;
import com.warehouse.process.domain.model.InitializeProcessCommand;
import com.warehouse.process.domain.port.primary.ProcessPort;
import com.warehouse.process.infrastructure.adapter.primary.mapper.RequestMapper;
import com.warehouse.process.infrastructure.adapter.primary.mapper.ResponseMapper;
import com.warehouse.process.infrastructure.dto.InitializeProcessRequestDto;
import com.warehouse.process.infrastructure.dto.ProcessDetailsDto;
import com.warehouse.process.infrastructure.dto.ProcessIdDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProcessResourceAdapter implements ProcessHubApiService {

    private static final Logger log = LoggerFactory.getLogger(ProcessResourceAdapter.class);

    private final ProcessPort processPort;

    private final CurrentOperatorService currentOperatorService;

    public ProcessResourceAdapter(final ProcessPort processPort, final CurrentOperatorService currentOperatorService) {
        this.processPort = processPort;
        this.currentOperatorService = currentOperatorService;
    }

    @Override
    public ProcessIdDto initialize(final InitializeProcessRequestDto request) {
        final InitializeProcessCommand command = RequestMapper.map(request, currentOperatorService.getCurrentOperatorId());
        final ProcessId processId = this.processPort.initialize(command);
        return ResponseMapper.map(processId);
    }

    @Override
    public ProcessDetailsDto getProcess(final ProcessIdDto processId) {
        return ResponseMapper.map(this.processPort.findByIdForCurrentDepartment(new ProcessId(processId.value())));
    }
}
