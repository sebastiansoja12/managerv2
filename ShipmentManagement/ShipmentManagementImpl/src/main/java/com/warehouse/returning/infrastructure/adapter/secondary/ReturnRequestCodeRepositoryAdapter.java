package com.warehouse.returning.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.repository.NoOperatorContextRepository;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.returning.application.port.secondary.ReturnRequestCodeRepository;
import com.warehouse.returning.domain.model.ReturnRequestCode;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnRequestCodeEntity;

public class ReturnRequestCodeRepositoryAdapter implements ReturnRequestCodeRepository {

    private static final String SHIPMENT_ID = "shipmentId.value";
    private static final String CREATED_AT = "createdAt";
    private static final String EXPIRES_AT = "expiresAt";

    private final OperatorFilteredRepository<ReturnRequestCodeEntity> repository;
    private final NoOperatorContextRepository<ReturnRequestCodeEntity> allOperatorsRepository;

    public ReturnRequestCodeRepositoryAdapter(
            final OperatorFilteredRepository<ReturnRequestCodeEntity> repository,
            final NoOperatorContextRepository<ReturnRequestCodeEntity> allOperatorsRepository) {
        this.repository = repository;
        this.allOperatorsRepository = allOperatorsRepository;
    }

    @Override
    public void save(final ReturnRequestCode returnRequestCode) {
        repository.update(new ReturnRequestCodeEntity(returnRequestCode.state()));
    }

    @Override
    public Optional<ReturnRequestCode> findActive(final ShipmentId shipmentId, final Instant now) {
        return repository.createCriteria(ReturnRequestCodeEntity.class)
                .eq(SHIPMENT_ID, shipmentId.getValue())
                .isNull("usedAt")
                .gt(EXPIRES_AT, now)
                .desc(CREATED_AT)
                .maxResults(1)
                .one()
                .map(entity -> ReturnRequestCode.rehydrate(entity.toState()));
    }

    @Override
    public long countIssuedSince(final ShipmentId shipmentId, final Instant since) {
        return repository.createCriteria(ReturnRequestCodeEntity.class)
                .eq(SHIPMENT_ID, shipmentId.getValue())
                .ge(CREATED_AT, since)
                .count();
    }

    @Override
    public void deleteExpiredBefore(final Instant expiredBefore) {
        allOperatorsRepository.createCriteria(ReturnRequestCodeEntity.class)
                .lt(EXPIRES_AT, expiredBefore)
                .list()
                .forEach(repository::delete);
    }
}
