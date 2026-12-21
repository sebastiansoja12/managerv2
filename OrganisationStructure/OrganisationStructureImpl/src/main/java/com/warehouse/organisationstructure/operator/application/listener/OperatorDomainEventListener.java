package com.warehouse.organisationstructure.operator.application.listener;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.domain.event.OperatorCreatedEvent;
import com.warehouse.organisationstructure.operator.application.port.secondary.*;
import com.warehouse.organisationstructure.operator.application.service.OperatorConfigurationResolver;
import com.warehouse.organisationstructure.operator.application.port.primary.OperatorPort;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OperatorDomainEventListener {

    private final OperatorDepartmentNotifyPort operatorDepartmentNotifyPort;
    private final OperatorGeocodingConfigurationEventServicePort operatorGeocodingConfigurationEventServicePort;
    private final OperatorConfigurationEventServicePort operatorConfigurationEventServicePort;
    private final OperatorUserNotifyPort operatorUserNotifyPort;
    private final OperatorPort operatorPort;
    private final OperatorContextServicePort operatorContextServicePort;
    private final OperatorConfigurationResolver operatorConfigurationResolver;

    public OperatorDomainEventListener(
            final OperatorDepartmentNotifyPort operatorDepartmentNotifyPort,
            final OperatorGeocodingConfigurationEventServicePort operatorGeocodingConfigurationEventServicePort,
            final OperatorConfigurationEventServicePort operatorConfigurationEventServicePort,
            final OperatorUserNotifyPort operatorUserNotifyPort,
            final OperatorPort operatorPort,
            final OperatorContextServicePort operatorContextServicePort,
            final OperatorConfigurationResolver operatorConfigurationResolver) {
        this.operatorDepartmentNotifyPort = operatorDepartmentNotifyPort;
        this.operatorGeocodingConfigurationEventServicePort = operatorGeocodingConfigurationEventServicePort;
        this.operatorConfigurationEventServicePort = operatorConfigurationEventServicePort;
        this.operatorUserNotifyPort = operatorUserNotifyPort;
        this.operatorPort = operatorPort;
        this.operatorContextServicePort = operatorContextServicePort;
        this.operatorConfigurationResolver = operatorConfigurationResolver;
    }

    @EventListener
    public void handle(final OperatorCreatedEvent event) {
        final OperatorSnapshot snapshot = event.getSnapshot();
        operatorContextServicePort.runInContext(
                snapshot.operatorId(),
                () -> provisionOperator(snapshot, event.getTimestamp())
        );
    }

    private void provisionOperator(final OperatorSnapshot snapshot, final Instant timestamp) {
        final UserId userId = operatorUserNotifyPort.notifyOperatorCreated(
                snapshot,
                reservedUserId -> operatorContextServicePort.runInContext(
                        snapshot.operatorId(),
                        reservedUserId,
                        () -> {
                            operatorGeocodingConfigurationEventServicePort.publishOperatorCreated(snapshot, timestamp);
                            operatorDepartmentNotifyPort.notifyOperatorCreated(snapshot, reservedUserId);
                        }
                )
        );
        operatorPort.assignRegisteringUser(snapshot.operatorId(), userId);
        operatorContextServicePort.runInContext(
                snapshot.operatorId(),
                userId,
                () -> operatorConfigurationEventServicePort.publishOperatorCreated(snapshot,
                        operatorConfigurationResolver.resolve(snapshot), timestamp)
        );
    }
}
