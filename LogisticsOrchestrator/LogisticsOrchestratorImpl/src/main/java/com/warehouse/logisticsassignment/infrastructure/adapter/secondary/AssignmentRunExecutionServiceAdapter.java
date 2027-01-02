package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.DepartmentAssignmentRunId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.logisticsassignment.application.port.primary.DepartmentAssignmentPort;
import com.warehouse.logisticsassignment.application.port.secondary.AssignmentRunExecutionServicePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;

public class AssignmentRunExecutionServiceAdapter implements AssignmentRunExecutionServicePort {

    private static final Logger log = LoggerFactory.getLogger(AssignmentRunExecutionServiceAdapter.class);

    private final TaskExecutor taskExecutor;

    private final TenantContext tenantContext;

    private final TenantContextProvider tenantContextProvider;

    private final ObjectProvider<DepartmentAssignmentPort> departmentAssignmentPort;

    public AssignmentRunExecutionServiceAdapter(final TaskExecutor taskExecutor,
                                                final TenantContext tenantContext,
                                                final TenantContextProvider tenantContextProvider,
                                                final ObjectProvider<DepartmentAssignmentPort> departmentAssignmentPort) {
        this.taskExecutor = taskExecutor;
        this.tenantContext = tenantContext;
        this.tenantContextProvider = tenantContextProvider;
        this.departmentAssignmentPort = departmentAssignmentPort;
    }

    @Override
    public void submit(final DepartmentAssignmentRunId runId) {
        final TenantId tenantId = this.tenantContextProvider.currentTenantId();
        try {
            this.taskExecutor.execute(() -> this.tenantContext.runAs(tenantId,
                    () -> this.departmentAssignmentPort.getObject().process(runId)));
        } catch (final TaskRejectedException exception) {
            log.warn("Department assignment run {} was rejected by the executor; the recovery job will re-dispatch it",
                    runId.value());
        }
    }
}
