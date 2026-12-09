package com.warehouse.returning.infrastructure.adapter.secondary;

import java.time.Clock;
import java.util.UUID;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.returning.application.port.secondary.ReturnConsumedEventServicePort;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnConsumedEventEntity;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnProcessingStateEntity;

public class ReturnConsumedEventServiceAdapter implements ReturnConsumedEventServicePort {

    private static final String RETURN_PACKAGE_ID = "returnPackageId.value";
    private static final String EVENT_ID = "eventId";

    private final OperatorFilteredRepository<ReturnProcessingStateEntity> processingStateRepository;
    private final OperatorFilteredRepository<ReturnConsumedEventEntity> consumedEventRepository;
    private final Clock clock;

    public ReturnConsumedEventServiceAdapter(
            final OperatorFilteredRepository<ReturnProcessingStateEntity> processingStateRepository,
            final OperatorFilteredRepository<ReturnConsumedEventEntity> consumedEventRepository,
            final Clock clock) {
        this.processingStateRepository = processingStateRepository;
        this.consumedEventRepository = consumedEventRepository;
        this.clock = clock;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean lockAndCheckCancelled(final ReturnPackageId returnPackageId) {
        return processingStateRepository.createCriteria(ReturnProcessingStateEntity.class)
                .eq(RETURN_PACKAGE_ID, returnPackageId.value())
                .lockForUpdate()
                .one()
                .orElseGet(() -> processingStateRepository.updateAndFlush(new ReturnProcessingStateEntity(returnPackageId)))
                .isCancelled();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void markCancelled(final ReturnPackageId returnPackageId) {
        processingStateRepository.createCriteria(ReturnProcessingStateEntity.class)
                .eq(RETURN_PACKAGE_ID, returnPackageId.value())
                .lockForUpdate()
                .one()
                .ifPresent(state -> {
                    state.cancel();
                    processingStateRepository.update(state);
                });
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean tryConsume(final UUID eventId) {
        if (consumedEventRepository.createCriteria(ReturnConsumedEventEntity.class).eq(EVENT_ID, eventId).count() > 0) {
            return false;
        }
        consumedEventRepository.create(new ReturnConsumedEventEntity(eventId, clock.instant()));
        return true;
    }
}
