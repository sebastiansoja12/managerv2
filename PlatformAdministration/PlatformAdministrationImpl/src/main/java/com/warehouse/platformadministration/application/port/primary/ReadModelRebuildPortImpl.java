package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.primary.command.StartReadModelRebuildCommand;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.ReadModelRebuildServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.exception.ReadModelRebuildJobNotFoundException;
import com.warehouse.platformadministration.domain.vo.ReadModelRebuildJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class ReadModelRebuildPortImpl implements ReadModelRebuildPort {

    private static final Logger log = LoggerFactory.getLogger(ReadModelRebuildPortImpl.class);

    static final int MAX_RANGE_DAYS = 366;

    static final int LATEST_JOBS_LIMIT = 20;

    private final TenantServicePort tenantServicePort;

    private final ReadModelRebuildServicePort readModelRebuildServicePort;

    public ReadModelRebuildPortImpl(final TenantServicePort tenantServicePort,
                                    final ReadModelRebuildServicePort readModelRebuildServicePort) {
        this.tenantServicePort = tenantServicePort;
        this.readModelRebuildServicePort = readModelRebuildServicePort;
    }

    @Override
    public List<String> readModelTypes() {
        return readModelRebuildServicePort.readModelTypes();
    }

    @Override
    public ReadModelRebuildJob start(final TenantId tenantId, final StartReadModelRebuildCommand command) {
        requireTenant(tenantId);
        validate(command);
        final ReadModelRebuildJob job = readModelRebuildServicePort.start(tenantId, command);
        log.info("Platform owner started {} read model rebuild {} for tenant {}", command.readModelType(),
                job.jobId(), tenantId.value());
        return job;
    }

    @Override
    public ReadModelRebuildJob find(final UUID jobId) {
        return readModelRebuildServicePort.find(jobId)
                .orElseThrow(() -> new ReadModelRebuildJobNotFoundException(jobId));
    }

    @Override
    public List<ReadModelRebuildJob> findLatest(final TenantId tenantId) {
        requireTenant(tenantId);
        return readModelRebuildServicePort.findLatest(tenantId, LATEST_JOBS_LIMIT);
    }

    private void validate(final StartReadModelRebuildCommand command) {
        if (!readModelRebuildServicePort.readModelTypes().contains(command.readModelType())) {
            throw new IllegalArgumentException("Unknown read model type " + command.readModelType());
        }
        if (command.dateFrom() == null || command.dateTo() == null || command.dateFrom().isAfter(command.dateTo())) {
            throw new IllegalArgumentException("dateFrom must be less than or equal to dateTo");
        }
        if (ChronoUnit.DAYS.between(command.dateFrom(), command.dateTo()) > MAX_RANGE_DAYS) {
            throw new IllegalArgumentException("Read model rebuild range cannot exceed " + MAX_RANGE_DAYS + " days");
        }
    }

    private void requireTenant(final TenantId tenantId) {
        if (tenantServicePort.findScope(tenantId).isEmpty()) {
            throw new TenantNotFoundException(tenantId);
        }
    }
}
