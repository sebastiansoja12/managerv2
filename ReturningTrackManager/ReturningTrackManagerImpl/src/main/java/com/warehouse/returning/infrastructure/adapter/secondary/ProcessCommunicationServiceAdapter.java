package com.warehouse.returning.infrastructure.adapter.secondary;

import java.time.Clock;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.returning.api.event.ReturnTokenRedemptionRecordedIntegrationEvent;
import com.warehouse.returning.domain.port.secondary.ProcessCommunicationServicePort;
import com.warehouse.returning.domain.vo.ProcessId;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnTokenRedemptionEventMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;

public class ProcessCommunicationServiceAdapter implements ProcessCommunicationServicePort {

    private static final Logger log = LoggerFactory.getLogger(ProcessCommunicationServiceAdapter.class);

    private final IntegrationEventPublisher integrationEventPublisher;
    private final TransactionTemplate requiresNewTransaction;
    private final CurrentUserService currentUserService;
    private final Clock clock;

    public ProcessCommunicationServiceAdapter(final IntegrationEventPublisher integrationEventPublisher,
                                              final TransactionTemplate requiresNewTransaction,
                                              final CurrentUserService currentUserService,
                                              final Clock clock) {
        this.integrationEventPublisher = integrationEventPublisher;
        this.requiresNewTransaction = requiresNewTransaction;
        this.currentUserService = currentUserService;
        this.clock = clock;
    }

    @Override
    public void recordRedemption(final ProcessId processId, final ShipmentId shipmentId,
                                 final ReturnToken returnToken, final ReturnTokenValidation validation) {
        if (processId == null) {
            return;
        }
        try {
            final ReturnTokenRedemptionRecordedIntegrationEvent event = ReturnTokenRedemptionEventMapper.toEvent(processId, shipmentId, returnToken,
                    validation, currentUserService.currentOperatorId(), Instant.now(clock));
            requiresNewTransaction.executeWithoutResult(status -> integrationEventPublisher.publish(event));
        } catch (final RuntimeException exception) {
            log.warn("Return token redemption for process {} could not be recorded", processId.value(), exception);
        }
    }
}
