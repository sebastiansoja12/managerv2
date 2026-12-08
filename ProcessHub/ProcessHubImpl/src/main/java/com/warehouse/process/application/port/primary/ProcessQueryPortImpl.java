package com.warehouse.process.application.port.primary;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.application.port.primary.query.FindProcessLogsQuery;
import com.warehouse.process.application.port.primary.result.ProcessLogPage;
import com.warehouse.process.application.port.secondary.CurrentUserServicePort;
import com.warehouse.process.application.port.secondary.ProcessReadModelRepository;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.application.port.secondary.UserServicePort;
import com.warehouse.process.domain.exception.ProcessLogNotFoundException;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

@Transactional(readOnly = true)
public class ProcessQueryPortImpl implements ProcessQueryPort {

    private final ProcessRepository processRepository;
    private final ProcessReadModelRepository readModelRepository;
    private final CurrentUserServicePort currentUserServicePort;
    private final UserServicePort userServicePort;

    public ProcessQueryPortImpl(final ProcessRepository processRepository,
                                final ProcessReadModelRepository readModelRepository,
                                final CurrentUserServicePort currentUserServicePort,
                                final UserServicePort userServicePort) {
        this.processRepository = processRepository;
        this.readModelRepository = readModelRepository;
        this.currentUserServicePort = currentUserServicePort;
        this.userServicePort = userServicePort;
    }

    @Override
    public ProcessLogSnapshot findById(final ProcessId processId) {
        return this.currentUserServicePort.findCurrentSupplierId()
                .map(supplierId -> this.processRepository.findByIdForUser(processId, supplierId))
                .orElseGet(() -> this.processRepository.findById(processId))
                .map(ProcessLog::snapshot)
                .orElseThrow(() -> new ProcessLogNotFoundException("Process log not found"));
    }

    @Override
    public ProcessLogPage findAll(final FindProcessLogsQuery query) {
        return this.currentUserServicePort.findCurrentSupplierId()
                .map(supplierId -> this.readModelRepository.findPageForUser(query, supplierId))
                .orElseGet(() -> this.readModelRepository.findPage(query));
    }

    @Override
    public String findUsername(final UserId userId) {
        return this.userServicePort.getUsername(userId);
    }
}
