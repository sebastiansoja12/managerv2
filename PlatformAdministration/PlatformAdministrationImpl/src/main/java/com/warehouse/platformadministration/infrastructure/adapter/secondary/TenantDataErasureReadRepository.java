package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.platformadministration.infrastructure.adapter.secondary.entity.TenantDataErasureEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TenantDataErasureReadRepository extends JpaRepository<TenantDataErasureEntity, Long> {

    Optional<TenantDataErasureEntity> findFirstByTenantIdOrderByExecutedAtDesc(Long tenantId);
}
