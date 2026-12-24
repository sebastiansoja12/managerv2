package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.secondary.DepartmentAssignmentRunServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.service.TenantJobRegistry;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.DepartmentAssignmentRunView;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;
import com.warehouse.platformadministration.domain.vo.TenantProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class TenantAdminActionPortImpl implements TenantAdminActionPort {

    private static final Logger log = LoggerFactory.getLogger(TenantAdminActionPortImpl.class);

    static final int COURIER_ASSIGNMENT_RUNS_LIMIT = 50;

    private static final String ACTIVE_STATUS = "ACTIVE";

    private final TenantServicePort tenantServicePort;

    private final TenantJobRegistry tenantJobRegistry;

    private final DepartmentAssignmentRunServicePort departmentAssignmentRunServicePort;

    public TenantAdminActionPortImpl(final TenantServicePort tenantServicePort,
                                       final TenantJobRegistry tenantJobRegistry,
                                       final DepartmentAssignmentRunServicePort departmentAssignmentRunServicePort) {
        this.tenantServicePort = tenantServicePort;
        this.tenantJobRegistry = tenantJobRegistry;
        this.departmentAssignmentRunServicePort = departmentAssignmentRunServicePort;
    }

    @Override
    public List<TenantJobType> jobTypes() {
        return tenantJobRegistry.jobTypes();
    }

    @Override
    public TenantJobRun runJob(final TenantId tenantId, final TenantJobType jobType) {
        final TenantProfile tenant = tenantServicePort.findProfile(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
        if (!ACTIVE_STATUS.equals(tenant.status())) {
            throw new IllegalStateException("Jobs can be started only for an active tenant");
        }
        final TenantJobRun run = tenantJobRegistry.find(jobType)
                .orElseThrow(() -> new IllegalArgumentException("Unknown tenant job " + jobType))
                .run(tenantId);
        log.info("Platform owner ran job {} for tenant {}: affected={}, total={}, asynchronous={}", jobType,
                tenantId.value(), run.affected(), run.total(), run.asynchronous());
        return run;
    }

    @Override
    public List<DepartmentAssignmentRunView> findCourierAssignmentRuns(final TenantId tenantId) {
        if (tenantServicePort.findProfile(tenantId).isEmpty()) {
            throw new TenantNotFoundException(tenantId);
        }
        return departmentAssignmentRunServicePort.findLatest(tenantId, COURIER_ASSIGNMENT_RUNS_LIMIT);
    }
}
