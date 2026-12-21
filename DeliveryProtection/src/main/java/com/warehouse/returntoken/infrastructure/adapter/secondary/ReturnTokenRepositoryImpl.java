package com.warehouse.returntoken.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenRepository;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.infrastructure.adapter.secondary.mapper.ReturnTokenPersistenceMapper;

public class ReturnTokenRepositoryImpl implements ReturnTokenRepository {

    private final ReturnTokenReadRepository repository;

    private final ReturnTokenPersistenceMapper mapper;

    public ReturnTokenRepositoryImpl(final ReturnTokenReadRepository repository,
                                     final ReturnTokenPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<ReturnToken> findActiveByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return repository.findByShipmentIdAndStatusAndOperatorId(shipmentId, ReturnTokenStatus.ISSUED, operatorId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ReturnToken> findLatestByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return repository.findFirstByShipmentIdAndOperatorIdOrderByCreatedAtDesc(shipmentId, operatorId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsActiveByDigest(final DepartmentId departmentId, final String tokenDigest,
                                        final OperatorId operatorId) {
        return repository.existsByDepartmentIdAndTokenDigestAndStatusAndOperatorId(departmentId, tokenDigest,
                ReturnTokenStatus.ISSUED, operatorId);
    }

    @Override
    public Optional<ReturnToken> findActiveByDigest(final DepartmentId departmentId, final String tokenDigest,
                                                    final OperatorId operatorId) {
        return repository
                .findFirstByDepartmentIdAndTokenDigestAndStatusAndOperatorIdOrderByConsumedAtDesc(departmentId,
                        tokenDigest, ReturnTokenStatus.ISSUED, operatorId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ReturnToken> findLatestRedeemedByDigest(final DepartmentId departmentId,
                                                            final String tokenDigest,
                                                            final OperatorId operatorId) {
        return repository
                .findFirstByDepartmentIdAndTokenDigestAndStatusAndOperatorIdOrderByConsumedAtDesc(departmentId,
                        tokenDigest, ReturnTokenStatus.CONSUMED, operatorId)
                .map(mapper::toDomain);
    }

    @Override
    public void createOrUpdate(final ReturnToken returnToken) {
        repository.saveAndFlush(mapper.toEntity(returnToken));
    }
}
