package com.warehouse.process.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.process.application.port.primary.query.FindProcessLogsQuery;
import com.warehouse.process.application.port.primary.result.ProcessLogPage;
import com.warehouse.process.application.port.secondary.ProcessReadModelRepository;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.infrastructure.adapter.secondary.entity.read.CommunicationLogReadEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.read.ProcessLogReadEntity;
import com.warehouse.process.infrastructure.adapter.secondary.mapper.ProcessLogEntityMapper;

public class ProcessReadModelRepositoryImpl implements ProcessReadModelRepository {

    private static final String USER_ID = "deviceInformation.userId.value";

    private final OperatorFilteredRepository<ProcessLogReadEntity> processLogs;
    private final OperatorFilteredRepository<CommunicationLogReadEntity> communicationLogs;
    private final ProcessLogEntityMapper mapper;

    public ProcessReadModelRepositoryImpl(final OperatorFilteredRepository<ProcessLogReadEntity> processLogs,
                                          final OperatorFilteredRepository<CommunicationLogReadEntity> communicationLogs,
                                          final ProcessLogEntityMapper mapper) {
        this.processLogs = processLogs;
        this.communicationLogs = communicationLogs;
        this.mapper = mapper;
    }

    @Override
    public void sync(final ProcessLogSnapshot snapshot) {
        this.processLogs.update(this.mapper.toReadEntity(snapshot));
    }

    @Override
    public Optional<Instant> findModifiedAt(final ProcessId processId) {
        return this.processLogs.createCriteria(ProcessLogReadEntity.class)
                .eq("processId.value", processId.value())
                .one()
                .map(ProcessLogReadEntity::getModifiedAt);
    }

    @Override
    public ProcessLogPage findPage(final FindProcessLogsQuery query) {
        return page(query, UnaryOperator.identity());
    }

    @Override
    public ProcessLogPage findPageForUser(final FindProcessLogsQuery query, final UserId userId) {
        return page(query, criteria -> criteria.eq(USER_ID, userId.value()));
    }

    private ProcessLogPage page(final FindProcessLogsQuery query,
                                final UnaryOperator<Criteria<ProcessLogReadEntity>> filter) {
        final long total = filter.apply(this.processLogs.createCriteria(ProcessLogReadEntity.class)).count();
        final List<ProcessLogReadEntity> page = sorted(
                filter.apply(this.processLogs.createCriteria(ProcessLogReadEntity.class)), query)
                .firstResult(query.page() * query.size())
                .maxResults(query.size())
                .list();
        return new ProcessLogPage(withCommunicationLogs(page), query.page(), query.size(), total);
    }

    private Criteria<ProcessLogReadEntity> sorted(final Criteria<ProcessLogReadEntity> criteria,
                                                  final FindProcessLogsQuery query) {
        final String property = switch (query.sortField()) {
            case CREATED_AT -> "createdAt";
            case MODIFIED_AT -> "modifiedAt";
            case STATUS -> "status";
        };
        return query.ascending()
                ? criteria.asc(property).asc("processId.value")
                : criteria.desc(property).desc("processId.value");
    }

    private List<ProcessLogSnapshot> withCommunicationLogs(final List<ProcessLogReadEntity> page) {
        if (page.isEmpty()) {
            return List.of();
        }
        final List<UUID> processIds = page.stream().map(entity -> entity.getProcessId().value()).toList();
        final Map<ProcessId, List<CommunicationLogReadEntity>> logsByProcess = this.communicationLogs
                .createCriteria(CommunicationLogReadEntity.class)
                .in("processLog.processId.value", processIds)
                .list()
                .stream()
                .collect(Collectors.groupingBy(log -> log.getProcessLog().getProcessId()));
        return page.stream()
                .map(entity -> this.mapper.toSnapshot(entity,
                        logsByProcess.getOrDefault(entity.getProcessId(), List.of())))
                .toList();
    }
}
