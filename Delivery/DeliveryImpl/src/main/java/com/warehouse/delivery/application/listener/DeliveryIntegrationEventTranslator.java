package com.warehouse.delivery.application.listener;

import com.warehouse.delivery.api.event.DeliveryAcceptedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryAttemptRecordedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCanceledIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCompletedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCreatedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryModifiedIntegrationEvent;
import com.warehouse.delivery.application.port.secondary.DeliveryEventDataMapperPort;
import com.warehouse.delivery.domain.event.DeliveryAccepted;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import org.springframework.stereotype.Component;

@Component("delivery.deliveryIntegrationEventTranslator")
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
    public DeliveryAcceptedIntegrationEvent translate(final DeliveryAccepted event) {
        return new DeliveryAcceptedIntegrationEvent(this.deliveryEventDataMapper.map(event.getSnapshot()),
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
}
