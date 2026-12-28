package com.warehouse.delivery.infrastructure.adapter.secondary;

import com.warehouse.delivery.domain.enumeration.CourierAssignmentDateField;
import com.warehouse.delivery.domain.enumeration.DeliveryMethod;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;
import com.warehouse.delivery.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryState;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEntityMapper;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class DeliveryRepositoryImpl implements DeliveryRepository {

    private static final List<DeliveryStatus> ACTIVE = List.of(DeliveryStatus.CREATED, DeliveryStatus.IN_PROGRESS);

    private final TenantFilteredRepository<DeliveryEntity> repository;

    private final DeliveryEntityMapper mapper;

    public DeliveryRepositoryImpl(final TenantFilteredRepository<DeliveryEntity> repository,
                                  final DeliveryEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Delivery> findById(final DeliveryId deliveryId) {
        return deliveries().eq("id.id", deliveryId.getId()).one().map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Delivery> findActiveByTarget(final DeliveryTarget target) {
        return byTarget(target).in("status", ACTIVE).one().map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findByTarget(final DeliveryTarget target) {
        return toDomain(byTarget(target).desc("createdAt"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findRecent(final int offset, final int limit) {
        return toDomain(deliveries().desc("createdAt").firstResult(offset).maxResults(limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findByDepartment(final DepartmentId departmentId, final int offset, final int limit) {
        return toDomain(byDepartment(departmentId).desc("createdAt").firstResult(offset).maxResults(limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findBySupplier(final SupplierId supplierId, final int offset, final int limit) {
        return toDomain(deliveries().eq("carrier.supplierId.value", supplierId.value())
                .desc("createdAt").firstResult(offset).maxResults(limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findCollectedBy(final SupplierId supplierId, final int offset, final int limit) {
        return toDomain(deliveries().eq("collectedBy.supplierId.value", supplierId.value())
                .isNull("collectedBy.releasedAt")
                .in("status", ACTIVE)
                .desc("collectedBy.collectedAt").firstResult(offset).maxResults(limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findActiveByDepartment(final DepartmentId departmentId) {
        return toDomain(byDepartment(departmentId).in("status", ACTIVE));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findAllCreatedBetween(final LocalDateTime createdFromInclusive,
                                                final LocalDateTime createdToExclusive) {
        return toDomain(deliveries().ge("createdAt", createdFromInclusive).lt("createdAt", createdToExclusive));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<String> findTargetIdsWithCurrentDelivery(final DeliveryTargetType targetType,
                                                        final Collection<String> targetIds) {
        if (targetIds.isEmpty()) {
            return Set.of();
        }
        return deliveries()
                .eq("target.type", targetType)
                .in("target.id", targetIds)
                .ne("status", DeliveryStatus.CANCELED)
                .list().stream()
                .map(delivery -> delivery.getTarget().id())
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional(readOnly = true)
    public long countCreatedForDestinationBetween(final DepartmentId departmentId,
                                                  final LocalDateTime createdFromInclusive,
                                                  final LocalDateTime createdToExclusive) {
        return deliveries()
                .eq("destination.departmentId.value", departmentId.getValue())
                .ge("createdAt", createdFromInclusive)
                .lt("createdAt", createdToExclusive)
                .ne("status", DeliveryStatus.CANCELED)
                .count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveByDepartment(final DepartmentId departmentId) {
        return byDepartment(departmentId).in("status", ACTIVE).count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveBySupplier(final SupplierId supplierId) {
        return deliveries().eq("carrier.supplierId.value", supplierId.value()).in("status", ACTIVE).count();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AwaitingCourierDelivery> findAwaitingCourier(final AwaitingCourierQuery query) {
        return awaitingCourier(query).list().stream()
                .map(entity -> new AwaitingCourierDelivery(mapper.toDomain(entity), new DeliveryAssignmentCursor(
                        query.dateField() == CourierAssignmentDateField.CREATION ? entity.getCreatedAt()
                                : entity.getCurrentDepartmentSince(), entity.getId())))
                .toList();
    }

    @Override
    @Transactional
    public boolean assignCourier(final Delivery delivery) {
        final DeliveryState state = delivery.state();
        final DeliveryCarrier carrier = state.snapshot().carrier();
        final boolean assigned = repository.createUpdate(DeliveryEntity.class)
                .set("carrier.supplierId.value", carrier.supplierId().value())
                .set("carrier.vehicleId.value", carrier.vehicleId() == null ? null : carrier.vehicleId().value())
                .increment("version")
                .eq("id.id", state.snapshot().deliveryId().getId())
                .eq("version", state.version())
                .isNull("carrier.supplierId.value")
                .execute() == 1;
        if (assigned) {
            delivery.applyPersistedVersion(state.version() + 1);
        }
        return assigned;
    }

    @Override
    @Transactional
    public void createOrUpdate(final Delivery delivery) {
        final DeliveryEntity entity = mapper.toEntity(delivery);
        if (entity.getVersion() == null) {
            repository.create(entity);
            delivery.applyPersistedVersion(entity.getVersion());
        } else {
            delivery.applyPersistedVersion(repository.updateAndFlush(entity).getVersion());
        }
    }

    private Criteria<DeliveryEntity> deliveries() {
        return repository.createCriteria(DeliveryEntity.class);
    }

    private Criteria<DeliveryEntity> awaitingCourier(final AwaitingCourierQuery query) {
        final String eventTime = query.dateField() == CourierAssignmentDateField.CREATION ? "createdAt"
                : "currentDepartmentSince";
        final Criteria<DeliveryEntity> criteria = deliveries()
                .eq("destination.departmentId.value", query.targetDepartmentId().getValue())
                .isNull("carrier.supplierId.value")
                .in("status", ACTIVE)
                .eq("target.type", DeliveryTargetType.SHIPMENT)
                .eq("destination.method", DeliveryMethod.COURIER)
                .ge(eventTime, query.range().fromInclusive())
                .lt(eventTime, query.range().toExclusive());
        if (query.after() != null) {
            final CriteriaBuilder builder = criteria.getCriteriaBuilder();
            final Root<DeliveryEntity> root = criteria.getRoot();
            criteria.and(builder.or(
                    builder.greaterThan(root.get(eventTime), query.after().eventTime()),
                    builder.and(builder.equal(root.get(eventTime), query.after().eventTime()),
                            builder.greaterThan(root.get("id").get("id"), query.after().deliveryId().getId()))));
        }
        return criteria.asc(eventTime).asc("id.id").maxResults(query.limit());
    }

    private Criteria<DeliveryEntity> byTarget(final DeliveryTarget target) {
        return deliveries().eq("target.type", target.type()).eq("target.id", target.id());
    }

    private Criteria<DeliveryEntity> byDepartment(final DepartmentId departmentId) {
        final Criteria<DeliveryEntity> criteria = deliveries();
        final CriteriaBuilder criteriaBuilder = criteria.getCriteriaBuilder();
        final Root<DeliveryEntity> root = criteria.getRoot();
        return criteria.and(criteriaBuilder.or(
                criteriaBuilder.equal(root.get("origin").get("departmentId").get("value"), departmentId.getValue()),
                criteriaBuilder.equal(root.get("destination").get("departmentId").get("value"),
                        departmentId.getValue())));
    }

    private List<Delivery> toDomain(final Criteria<DeliveryEntity> criteria) {
        return criteria.list().stream().map(mapper::toDomain).toList();
    }
}
