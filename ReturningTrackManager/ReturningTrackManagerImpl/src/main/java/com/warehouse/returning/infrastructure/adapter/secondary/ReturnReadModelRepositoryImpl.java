package com.warehouse.returning.infrastructure.adapter.secondary;

import com.warehouse.returning.application.port.secondary.ReturnReadModelRepository;
import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.TenantId;
import com.warehouse.returning.domain.vo.ReturnPackageSnapshot;
import com.warehouse.returning.domain.vo.ReturnPage;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnReadModelEntity;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnReadModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class ReturnReadModelRepositoryImpl implements ReturnReadModelRepository {

    private final ReturnReadModelEntityRepository repository;

    public ReturnReadModelRepositoryImpl(final ReturnReadModelEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public void sync(final ReturnPackageSnapshot snapshot) {
        repository.save(ReturnReadModelMapper.map(snapshot));
    }

    @Override
    public ReturnPage findByDepartmentIdAndTenantId(final DepartmentId departmentId, final TenantId tenantId,
                                                      final int page, final int size) {
        final PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        final Page<ReturnReadModelEntity> result = repository.findByDepartmentIdAndTenantId(
                new com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.DepartmentId(
                        departmentId.value()),
                new com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.TenantId(
                        tenantId.value()),
                pageRequest);
        return new ReturnPage(
                result.getContent().stream().map(ReturnReadModelMapper::map).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }
}
