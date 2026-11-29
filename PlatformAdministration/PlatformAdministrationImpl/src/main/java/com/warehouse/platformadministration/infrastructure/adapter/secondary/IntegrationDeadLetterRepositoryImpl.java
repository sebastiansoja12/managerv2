package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.platformadministration.application.port.secondary.IntegrationDeadLetterRepository;
import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.model.IntegrationDeadLetter;
import com.warehouse.platformadministration.domain.vo.DeadLetterSource;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper.IntegrationDeadLetterEntityMapper;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

public class IntegrationDeadLetterRepositoryImpl implements IntegrationDeadLetterRepository {

    private final IntegrationDeadLetterReadRepository repository;

    private final IntegrationDeadLetterEntityMapper mapper;

    public IntegrationDeadLetterRepositoryImpl(final IntegrationDeadLetterReadRepository repository,
                                               final IntegrationDeadLetterEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public boolean exists(final DeadLetterSource source) {
        return repository.existsByDltTopicAndDltPartitionAndDltOffset(source.topic(), source.partition(),
                source.offset());
    }

    @Override
    public Optional<IntegrationDeadLetter> find(final IntegrationDeadLetterId id) {
        return repository.findById(id).map(mapper::toModel);
    }

    @Override
    public List<IntegrationDeadLetter> findByStatus(final IntegrationDeadLetterStatus status, final int limit) {
        return repository.findByStatusOrderByFailedAtDesc(status, PageRequest.of(0, limit)).stream()
                .map(mapper::toModel)
                .toList();
    }

    @Override
    public void save(final IntegrationDeadLetter deadLetter) {
        repository.saveAndFlush(mapper.toEntity(deadLetter));
    }
}
