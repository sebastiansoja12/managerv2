package com.warehouse.logisticsdelivery.application.listener;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.logisticsdelivery.api.event.*;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryEventDataMapperPort;
import com.warehouse.logisticsdelivery.domain.event.*;
import org.springframework.stereotype.Component;

@Component
public class DeliveryIntegrationEventTranslator {

    private final DeliveryEventDataMapperPort deliveryEventDataMapper;

    public DeliveryIntegrationEventTranslator(final DeliveryEventDataMapperPort deliveryEventDataMapper) {
        this.deliveryEventDataMapper = deliveryEventDataMapper;
    }

    @IntegrationEventTranslation
    public DeliveryCreatedIntegrationEvent translate(final DeliveryCreated event) {
        return new DeliveryCreatedIntegrationEvent(this.deliveryEventDataMapper.map(event.getSnapshot()),
                event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryModifiedIntegrationEvent translate(final DeliveryModified event) {
        return new DeliveryModifiedIntegrationEvent(this.deliveryEventDataMapper.map(event.getSnapshot()),
                event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryAttemptRecordedIntegrationEvent translate(final DeliveryAttemptRecorded event) {
        return new DeliveryAttemptRecordedIntegrationEvent(this.deliveryEventDataMapper.map(event.getSnapshot()),
                event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryCompletedIntegrationEvent translate(final DeliveryCompleted event) {
        return new DeliveryCompletedIntegrationEvent(this.deliveryEventDataMapper.map(event.getSnapshot()),
                event.getTimestamp());
    }

    @IntegrationEventTranslation
    public DeliveryCanceledIntegrationEvent translate(final DeliveryCanceled event) {
        return new DeliveryCanceledIntegrationEvent(this.deliveryEventDataMapper.map(event.getSnapshot()),
                event.getTimestamp());
    }
    @IntegrationEventTranslation
    public DeliveryAcceptedIntegrationEvent translate(final DeliveryAccepted event) {
        return new DeliveryAcceptedIntegrationEvent(this.deliveryEventDataMapper.map(event.getSnapshot()),
                event.getTimestamp());
    }
}
