package com.warehouse.delivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadFilter;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadSortField;
import com.warehouse.delivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.delivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryReadModelMapper;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class DeliveryReadModelRepositoryImpl implements DeliveryReadModelRepository {

    private final TenantFilteredRepository<DeliveryReadEntity> repository;
    private final DeliveryReadModelMapper mapper;

    public DeliveryReadModelRepositoryImpl(final TenantFilteredRepository<DeliveryReadEntity> repository,
                                           final DeliveryReadModelMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void sync(final DeliveryReadModelSnapshot delivery) {
        final DeliveryReadEntity entity = this.mapper.toEntity(delivery);
        find(delivery.delivery().deliveryId()).ifPresentOrElse(current -> {
            if (!current.isNewerThan(delivery.occurredAt())) {
                this.repository.update(entity);
            }
        }, () -> this.repository.create(entity));
    }

    @Override
    public DeliveryReadPage search(final SearchDeliveriesCommand command) {
        final DeliveryReadFilter filter = command.filter();
        final Criteria<DeliveryReadEntity> criteria = this.repository.createCriteria(DeliveryReadEntity.class);
        final CriteriaBuilder criteriaBuilder = criteria.getCriteriaBuilder();
        final Root<DeliveryReadEntity> root = criteria.getRoot();
        if (!filter.shipmentIds().isEmpty()) {
            criteria.eq("target.type", DeliveryTargetType.SHIPMENT);
            criteria.in("target.id", filter.shipmentIds().stream()
                    .map(DeliveryTarget::shipment)
                    .map(DeliveryTarget::id)
                    .toList());
        }
        if (filter.text() != null) {
            final String pattern = "%" + filter.text().toLowerCase(Locale.ROOT) + "%";
            criteria.and(criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("id").get("id")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("target").get("id")), pattern)));
        }
        if (!filter.statuses().isEmpty()) {
            criteria.in("status", filter.statuses());
        }
        final List<DeliveryStatus> hiddenStatuses = hiddenStatuses(filter);
        if (!hiddenStatuses.isEmpty()) {
            criteria.notIn("status", hiddenStatuses);
        }
        if (!filter.lastStepStatuses().isEmpty()) {
            criteria.in("lastStepStatus", filter.lastStepStatuses());
        }
        if (!filter.attemptResults().isEmpty()) {
            criteria.in("attemptResult", filter.attemptResults());
        }
        if (filter.targetType() != null) {
            criteria.eq("target.type", filter.targetType());
        }
        if (filter.method() != null) {
            criteria.eq("destinationMethod", filter.method());
        }
        if (filter.departmentId() != null) {
            criteria.and(criteriaBuilder.or(
                    criteriaBuilder.equal(root.get("originDepartmentId").get("value"), filter.departmentId().getValue()),
                    criteriaBuilder.equal(root.get("destinationDepartmentId").get("value"),
                            filter.departmentId().getValue())));
        }
        if (filter.currentDepartmentId() != null) {
            criteria.eq("currentDepartmentId.value", filter.currentDepartmentId().getValue());
        }
        if (filter.missingDestination()) {
            criteria.eq("target.type", DeliveryTargetType.SHIPMENT);
            criteria.isNull("destinationDepartmentId.value");
        }
        if (filter.createdFrom() != null) {
            criteria.ge("createdAt", filter.createdFrom().atStartOfDay());
        }
        if (filter.createdTo() != null) {
            criteria.lt("createdAt", filter.createdTo().plusDays(1).atStartOfDay());
        }
        final List<Order> orders = new ArrayList<>(sortPaths(root, criteriaBuilder, command.sort().field()).stream()
                .map(path -> command.sort().ascending() ? criteriaBuilder.asc(path) : criteriaBuilder.desc(path))
                .toList());
        orders.add(criteriaBuilder.desc(root.get("createdAt")));
        orders.add(criteriaBuilder.asc(root.get("id").get("id")));
        criteria.build().orderBy(orders);
        final List<DeliveryReadItem> items = criteria
                .firstResult(command.page() * command.size())
                .maxResults(command.size() + 1)
                .list().stream()
                .map(this.mapper::toItem)
                .toList();
        final boolean hasNext = items.size() > command.size();
        return new DeliveryReadPage(hasNext ? items.subList(0, command.size()) : items, command.page(),
                command.size(), hasNext);
    }

    private List<DeliveryStatus> hiddenStatuses(final DeliveryReadFilter filter) {
        final List<DeliveryStatus> hidden = new ArrayList<>();
        if (filter.hideCanceled()) {
            hidden.add(DeliveryStatus.CANCELED);
        }
        if (filter.hideClosed()) {
            hidden.add(DeliveryStatus.CLOSED);
        }
        return hidden;
    }

    private List<Expression<?>> sortPaths(final Root<DeliveryReadEntity> root, final CriteriaBuilder criteriaBuilder,
                                          final DeliveryReadSortField field) {
        return switch (field) {
            case CREATED -> List.of(root.get("createdAt"));
            case CLOSED_AT -> List.of(root.get("closedAt"));
            case TARGET -> List.of(criteriaBuilder.length(root.get("target").get("id")), root.get("target").get("id"));
            case LAST_STEP_STATUS -> List.of(root.get("lastStepStatus"));
            case STATUS -> List.of(root.get("status"));
            case METHOD -> List.of(root.get("destinationMethod"));
            case STEP_COUNT -> List.of(root.get("stepCount"));
        };
    }

    private Optional<DeliveryReadEntity> find(final DeliveryId deliveryId) {
        return this.repository.createCriteria(DeliveryReadEntity.class)
                .eq("id.id", deliveryId.getId())
                .maxResults(1)
                .one();
    }
}
