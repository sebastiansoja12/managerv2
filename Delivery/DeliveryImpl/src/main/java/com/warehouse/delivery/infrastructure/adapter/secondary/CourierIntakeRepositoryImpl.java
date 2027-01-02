package com.warehouse.delivery.infrastructure.adapter.secondary;

import java.util.List;

import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.delivery.application.port.primary.command.SearchCourierIntakesCommand;
import com.warehouse.delivery.application.port.primary.result.CourierIntakePage;
import com.warehouse.delivery.application.port.secondary.CourierIntakeRepository;
import com.warehouse.delivery.domain.vo.CourierIntake;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.CourierIntakeEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.CourierIntakeEntityMapper;

public class CourierIntakeRepositoryImpl implements CourierIntakeRepository {

    private final TenantFilteredRepository<CourierIntakeEntity> repository;

    private final CourierIntakeEntityMapper mapper;

    public CourierIntakeRepositoryImpl(final TenantFilteredRepository<CourierIntakeEntity> repository,
                                       final CourierIntakeEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void createOrUpdate(final CourierIntake intake) {
        this.repository.update(this.mapper.toEntity(intake));
    }

    @Override
    public CourierIntakePage search(final SearchCourierIntakesCommand command) {
        final Criteria<CourierIntakeEntity> criteria = this.repository.createCriteria(CourierIntakeEntity.class);
        if (command.supplierId() != null) {
            criteria.eq("courier.supplierId.value", command.supplierId().value());
        }
        if (command.departmentId() != null) {
            criteria.eq("departmentId.value", command.departmentId().getValue());
        }
        if (command.targetType() != null) {
            criteria.eq("target.type", command.targetType());
        }
        if (command.broughtFrom() != null) {
            criteria.ge("broughtAt", command.broughtFrom().atStartOfDay());
        }
        if (command.broughtTo() != null) {
            criteria.lt("broughtAt", command.broughtTo().plusDays(1).atStartOfDay());
        }
        final List<CourierIntake> items = criteria
                .desc("broughtAt")
                .desc("stepId.value")
                .firstResult(command.page() * command.size())
                .maxResults(command.size() + 1)
                .list().stream()
                .map(this.mapper::toDomain)
                .toList();
        final boolean hasNext = items.size() > command.size();
        return new CourierIntakePage(hasNext ? items.subList(0, command.size()) : items, command.page(),
                command.size(), hasNext);
    }
}
