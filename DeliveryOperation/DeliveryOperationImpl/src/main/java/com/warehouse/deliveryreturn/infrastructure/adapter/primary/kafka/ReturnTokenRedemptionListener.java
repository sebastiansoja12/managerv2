package com.warehouse.deliveryreturn.infrastructure.adapter.primary.kafka;


import org.springframework.stereotype.Component;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.ReturnTokenRedemptionCommunicationEvent;
import com.warehouse.returning.api.event.ReturnTokenRedemptionRecordedIntegrationEvent;

@Component
public class ReturnTokenRedemptionListener {

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final TenantContext operatorContext;

    public ReturnTokenRedemptionListener(final ProcessHubEventPublisher processHubEventPublisher,
                                         final TenantContext operatorContext) {
        this.processHubEventPublisher = processHubEventPublisher;
        this.operatorContext = operatorContext;
    }

    @IntegrationEventListener(group = "delivery-operation-return-token-redemption")
    public void handle(final ReturnTokenRedemptionRecordedIntegrationEvent event) {
        operatorContext.runAs(new TenantId(event.operatorId().value()), () ->
                processHubEventPublisher.publish(new ReturnTokenRedemptionCommunicationEvent(
                        new ProcessId(event.processId().value()),
                        ServiceType.RETURNING_TRACK_MANAGER,
                        ServiceType.DELIVERY_PROTECTION,
                        ProcessType.RETURN,
                        ServiceCall.recorded(event.occurredAt(), event.request(), event.response(),
                                event.faultDescription()))));
    }
}
