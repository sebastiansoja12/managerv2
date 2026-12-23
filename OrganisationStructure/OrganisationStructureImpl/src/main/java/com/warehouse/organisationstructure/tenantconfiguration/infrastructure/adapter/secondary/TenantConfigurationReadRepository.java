package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.entity.TenantConfigurationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("organisationstructure.tenantConfigurationReadRepository")
public interface TenantConfigurationReadRepository extends JpaRepository<TenantConfigurationEntity, TenantId> {
}
