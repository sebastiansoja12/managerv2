package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository("organisationstructure.tenantReadRepository")
public interface TenantReadRepository extends JpaRepository<TenantEntity, TenantId> {
    @Query("select max(o.tenantId.value) from organisationstructure.TenantEntity o")
    Optional<Long> findMaxTenantIdValue();
}
