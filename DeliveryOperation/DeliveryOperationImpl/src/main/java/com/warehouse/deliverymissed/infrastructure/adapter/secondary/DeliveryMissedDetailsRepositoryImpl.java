package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryMissedDetailsRepository;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.DeliveryMissedDetailsEntity;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.mapper.DeliveryMissedDetailsEntityMapper;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

public class DeliveryMissedDetailsRepositoryImpl implements DeliveryMissedDetailsRepository {

    private final OperatorFilteredRepository<DeliveryMissedDetailsEntity> deliveryMissedDetailsRepository;

    public DeliveryMissedDetailsRepositoryImpl(
            final OperatorFilteredRepository<DeliveryMissedDetailsEntity> deliveryMissedDetailsRepository) {
        this.deliveryMissedDetailsRepository = deliveryMissedDetailsRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryAttemptNumber countAttemptsBefore(final ShipmentId shipmentId, final Instant before) {
        final long count = this.deliveryMissedDetailsRepository.createCriteria(DeliveryMissedDetailsEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .lt("created", before)
                .count();
        return new DeliveryAttemptNumber((int) count);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(final ShipmentId shipmentId, final DeliveryAttemptNumber deliveryAttemptNumber) {
        return this.deliveryMissedDetailsRepository.createCriteria(DeliveryMissedDetailsEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .eq("deliveryAttemptNumber", deliveryAttemptNumber.value())
                .count() > 0;
    }

    @Override
    @Transactional
    public void saveAll(final List<DeliveryMissed> deliveryMisses) {
        for (final DeliveryMissed deliveryMissed : deliveryMisses) {
            final DeliveryMissedDetailsEntity entity = DeliveryMissedDetailsEntityMapper.toEntity(deliveryMissed);
            this.deliveryMissedDetailsRepository.create(entity);
        }
    }

    @Override
    public DeliveryAttemptNumber countAttempts(final ShipmentId shipmentId) {
        final long count = this.deliveryMissedDetailsRepository.createCriteria(DeliveryMissedDetailsEntity.class)
                .eq("shipmentId.value", shipmentId.getValue())
                .count();
        return new DeliveryAttemptNumber((int) count);
    }
}
