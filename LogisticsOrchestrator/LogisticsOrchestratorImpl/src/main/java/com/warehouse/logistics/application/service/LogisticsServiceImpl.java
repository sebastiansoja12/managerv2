package com.warehouse.logistics.application.service;

import com.warehouse.logistics.application.port.primary.command.LogisticsRequest;
import com.warehouse.logistics.application.port.primary.result.LogisticsResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryAttemptServicePort;
import com.warehouse.logistics.application.port.secondary.DepartmentServicePort;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;

import java.util.Set;
import java.util.stream.Collectors;

public class LogisticsServiceImpl implements LogisticsService {

    private final DeliveryAttemptServicePort deliveryAttemptServicePort;
    private final DepartmentServicePort departmentServicePort;
    private final TenantContextProvider tenantContextProvider;

    public LogisticsServiceImpl(final DeliveryAttemptServicePort deliveryAttemptServicePort,
                                final DepartmentServicePort departmentServicePort,
                                final TenantContextProvider tenantContextProvider) {
        this.deliveryAttemptServicePort = deliveryAttemptServicePort;
        this.departmentServicePort = departmentServicePort;
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public Set<LogisticsResponse> save(final Set<LogisticsRequest> logisticsRequests) {
        return logisticsRequests.stream()
                .map(this::process)
                .collect(Collectors.toSet());
    }

    private LogisticsResponse process(final LogisticsRequest request) {
        final UserId userId = tenantContextProvider.currentUserId();
        final DepartmentId departmentId = departmentServicePort.findIdByCode(request.getDepartmentCode());
        return deliveryAttemptServicePort.recordAttempt(request, userId, departmentId);
    }
}
