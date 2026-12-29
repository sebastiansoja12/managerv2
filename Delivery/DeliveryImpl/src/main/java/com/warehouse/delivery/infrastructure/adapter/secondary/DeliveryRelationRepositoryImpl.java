package com.warehouse.delivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.domain.vo.DeliveryRelation;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryRelationEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryRelationEntityMapper;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;

import java.util.List;

public class DeliveryRelationRepositoryImpl implements DeliveryRelationRepository {

    private final TenantFilteredRepository<DeliveryRelationEntity> repository;

    private final DeliveryRelationEntityMapper mapper;

    public DeliveryRelationRepositoryImpl(final TenantFilteredRepository<DeliveryRelationEntity> repository,
                                          final DeliveryRelationEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void save(final DeliveryRelation relation) {
        this.repository.create(this.mapper.toEntity(relation));
    }

    @Override
    public List<DeliveryRelation> findByDeliveryId(final DeliveryId deliveryId) {
        final Criteria<DeliveryRelationEntity> criteria =
                this.repository.createCriteria(DeliveryRelationEntity.class);
        final CriteriaBuilder builder = criteria.getCriteriaBuilder();
        final Path<Object> key = criteria.getRoot().get("id");
        return criteria.and(builder.or(
                        builder.equal(key.get("earlierDeliveryId").get("id"), deliveryId.getId()),
                        builder.equal(key.get("laterDeliveryId").get("id"), deliveryId.getId())))
                .asc("createdAt")
                .list().stream()
                .map(this.mapper::toDomain)
                .toList();
    }
}
