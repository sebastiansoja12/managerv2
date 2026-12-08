package com.warehouse.process.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.vo.ProcessLogState;
import com.warehouse.process.infrastructure.adapter.secondary.entity.write.ProcessLogWriteEntity;
import com.warehouse.process.infrastructure.adapter.secondary.mapper.ProcessLogEntityMapper;

import jakarta.persistence.criteria.JoinType;

public class ProcessRepositoryImpl implements ProcessRepository {

    private final OperatorFilteredRepository<ProcessLogWriteEntity> repository;
    private final ProcessLogEntityMapper mapper;

    public ProcessRepositoryImpl(final OperatorFilteredRepository<ProcessLogWriteEntity> repository,
                                 final ProcessLogEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void save(final ProcessLog processLog) {
        final ProcessLogState state = processLog.state();
        final ProcessLogWriteEntity entity = this.mapper.toWriteEntity(state);
        if (state.version() == null) {
            this.repository.create(entity);
        } else {
            this.repository.update(entity);
        }
    }

    @Override
    public Optional<ProcessLog> findById(final ProcessId processId) {
        return byId(processId)
                .one()
                .map(this.mapper::toProcessLog);
    }

    @Override
    public Optional<ProcessLog> findByIdForUpdate(final ProcessId processId) {
        return this.repository.createCriteria(ProcessLogWriteEntity.class)
                .eq("processId.value", processId.value())
                .lockForUpdate()
                .one()
                .map(this.mapper::toProcessLog);
    }

    @Override
    public Optional<ProcessLog> findByIdForUser(final ProcessId processId, final UserId userId) {
        return byId(processId)
                .eq("deviceInformation.userId.value", userId.value())
                .one()
                .map(this.mapper::toProcessLog);
    }

    private Criteria<ProcessLogWriteEntity> byId(final ProcessId processId) {
        final Criteria<ProcessLogWriteEntity> criteria = this.repository.createCriteria(ProcessLogWriteEntity.class);
        criteria.getRoot().fetch("communicationLogs", JoinType.LEFT);
        return criteria.eq("processId.value", processId.value());
    }
}
