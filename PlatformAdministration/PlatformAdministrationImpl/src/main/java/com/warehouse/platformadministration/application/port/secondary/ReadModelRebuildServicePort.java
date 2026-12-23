package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.primary.command.StartReadModelRebuildCommand;
import com.warehouse.platformadministration.domain.vo.ReadModelRebuildJob;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReadModelRebuildServicePort {

    List<String> readModelTypes();

    ReadModelRebuildJob start(final TenantId operatorId, final StartReadModelRebuildCommand command);

    Optional<ReadModelRebuildJob> find(final UUID jobId);

    List<ReadModelRebuildJob> findLatest(final TenantId operatorId, final int limit);
}
