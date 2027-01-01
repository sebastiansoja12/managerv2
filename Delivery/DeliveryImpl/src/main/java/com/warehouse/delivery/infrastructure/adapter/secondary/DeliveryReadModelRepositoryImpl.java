package com.warehouse.delivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.delivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadFilter;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadSortField;
import com.warehouse.delivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.delivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryReadModelMapper;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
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
        find(delivery.deliveryId()).ifPresentOrElse(current -> {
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
        if (!filter.targets().isEmpty()) {
            criteria.and(criteriaBuilder.or(filter.targets().stream()
                    .map(target -> criteriaBuilder.and(
                            criteriaBuilder.equal(root.get("target").get("type"), target.type()),
                            criteriaBuilder.equal(root.get("target").get("id"), target.id())))
                    .toArray(Predicate[]::new)));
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

    @Override
    public List<DeliveryReadItem> findCourierWork(final CourierWorkFilter filter) {
        return courierWork(filter).list().stream()
                .map(this.mapper::toItem)
                .toList();
    }

    @Override
    public DeliveryReadPage searchCourierWork(final SearchCourierWorkCommand command) {
        final Criteria<DeliveryReadEntity> criteria = courierWork(command.filter());
        if (command.supplierId() == null) {
            criteria.isNull("supplierId.value");
        } else {
            criteria.eq("supplierId.value", command.supplierId().value());
        }
        final List<DeliveryReadItem> items = criteria
                .asc("createdAt")
                .asc("id.id")
                .firstResult(command.page() * command.size())
                .maxResults(command.size() + 1)
                .list().stream()
                .map(this.mapper::toItem)
                .toList();
        final boolean hasNext = items.size() > command.size();
        return new DeliveryReadPage(hasNext ? items.subList(0, command.size()) : items, command.page(),
                command.size(), hasNext);
    }

    private Criteria<DeliveryReadEntity> courierWork(final CourierWorkFilter filter) {
        final Criteria<DeliveryReadEntity> criteria = this.repository.createCriteria(DeliveryReadEntity.class)
                .eq("currentDepartmentId.value", filter.departmentId().getValue());
        final CriteriaBuilder criteriaBuilder = criteria.getCriteriaBuilder();
        final Root<DeliveryReadEntity> root = criteria.getRoot();
        criteria.and(criteriaBuilder.or(
                criteriaBuilder.isNotNull(root.get("supplierId").get("value")),
                criteriaBuilder.and(
                        criteriaBuilder.equal(root.get("destinationMethod"), DeliveryMethod.COURIER),
                        criteriaBuilder.equal(root.get("destinationDepartmentId").get("value"),
                                filter.departmentId().getValue()))));
        if (filter.state() == CourierWorkState.COMPLETED) {
            return criteria.eq("status", DeliveryStatus.CLOSED)
                    .ge("closedAt", filter.day().atStartOfDay())
                    .lt("closedAt", filter.day().plusDays(1).atStartOfDay());
        }
        criteria.in("status", List.of(DeliveryStatus.CREATED, DeliveryStatus.IN_PROGRESS));
        return filter.state() == CourierWorkState.FAILED
                ? criteria.eq("lastStepStatus", DeliveryStepStatus.ATTEMPT_FAILED)
                : criteria.ne("lastStepStatus", DeliveryStepStatus.ATTEMPT_FAILED);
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
