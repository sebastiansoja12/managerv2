package com.warehouse.returntoken.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenRepository;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.infrastructure.adapter.secondary.mapper.ReturnTokenToEntityMapper;

public class ReturnTokenRepositoryImpl implements ReturnTokenRepository {

    private final ReturnTokenReadRepository repository;

    private final ReturnTokenToEntityMapper toEntityMapper = new ReturnTokenToEntityMapper();

    public ReturnTokenRepositoryImpl(final ReturnTokenReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ReturnToken> findActiveByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return repository.findByShipmentIdAndStatusAndOperatorId(shipmentId, ReturnTokenStatus.ISSUED, operatorId)
                .map(toEntityMapper::map);
    }

    @Override
    public Optional<ReturnToken> findLatestByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId) {
        return repository.findFirstByShipmentIdAndOperatorIdOrderByCreatedAtDesc(shipmentId, operatorId)
                .map(toEntityMapper::map);
    }

    @Override
    public void createOrUpdate(final ReturnToken returnToken) {
        repository.save(toEntityMapper.map(returnToken));
    }
}
