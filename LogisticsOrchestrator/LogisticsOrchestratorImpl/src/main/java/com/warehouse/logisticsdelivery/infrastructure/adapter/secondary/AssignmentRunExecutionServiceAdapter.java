package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.DepartmentAssignmentRunId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.logisticsdelivery.application.port.primary.DepartmentAssignmentPort;
import com.warehouse.logisticsdelivery.application.port.secondary.AssignmentRunExecutionServicePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;

public class AssignmentRunExecutionServiceAdapter implements AssignmentRunExecutionServicePort {

    private static final Logger log = LoggerFactory.getLogger(AssignmentRunExecutionServiceAdapter.class);

    private final TaskExecutor taskExecutor;

    private final TenantContext operatorContext;

    private final TenantContextProvider operatorContextProvider;

    private final ObjectProvider<DepartmentAssignmentPort> departmentAssignmentPort;

    public AssignmentRunExecutionServiceAdapter(final TaskExecutor taskExecutor,
                                                final TenantContext operatorContext,
                                                final TenantContextProvider operatorContextProvider,
                                                final ObjectProvider<DepartmentAssignmentPort> departmentAssignmentPort) {
        this.taskExecutor = taskExecutor;
        this.operatorContext = operatorContext;
        this.operatorContextProvider = operatorContextProvider;
        this.departmentAssignmentPort = departmentAssignmentPort;
    }

    @Override
    public void submit(final DepartmentAssignmentRunId runId) {
        final TenantId operatorId = this.operatorContextProvider.currentOperatorId();
        try {
            this.taskExecutor.execute(() -> this.operatorContext.runAs(operatorId,
                    () -> this.departmentAssignmentPort.getObject().process(runId)));
        } catch (final TaskRejectedException exception) {
            log.warn("Department assignment run {} was rejected by the executor; the recovery job will re-dispatch it",
                    runId.value());
        }
    }
}
