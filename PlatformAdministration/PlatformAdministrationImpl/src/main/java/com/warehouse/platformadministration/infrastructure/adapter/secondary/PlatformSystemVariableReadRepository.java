package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.eventoutbox.system.SystemVariableKey;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.entity.PlatformSystemVariableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlatformSystemVariableReadRepository
        extends JpaRepository<PlatformSystemVariableEntity, SystemVariableKey> {
}
