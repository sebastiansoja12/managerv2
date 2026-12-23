package com.warehouse.deliveryreject.infrastructure.adapter.secondary;

import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.deliveryreject.application.port.secondary.RejectRepository;
import com.warehouse.deliveryreject.domain.model.DeliveryReject;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.entity.RejectReasonEntity;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.mapper.RejectReasonEntityMapper;

public class RejectRepositoryImpl implements RejectRepository {

    private final TenantFilteredRepository<RejectReasonEntity> rejectReasonRepository;

    public RejectRepositoryImpl(final TenantFilteredRepository<RejectReasonEntity> rejectReasonRepository) {
        this.rejectReasonRepository = rejectReasonRepository;
    }

    @Override
    public void create(final DeliveryReject deliveryReject) {
        this.rejectReasonRepository.create(RejectReasonEntityMapper.toEntity(deliveryReject));
    }
}
