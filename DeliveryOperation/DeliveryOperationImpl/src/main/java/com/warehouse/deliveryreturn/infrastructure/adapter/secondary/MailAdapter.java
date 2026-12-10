package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import com.warehouse.deliveryreturn.domain.port.secondary.MailServicePort;
import com.warehouse.deliveryreturn.domain.vo.DeliverableShipment;
import com.warehouse.mail.infrastructure.adapter.primary.event.NotificationDto;
import com.warehouse.mail.infrastructure.adapter.primary.event.NotificationEvent;
import com.warehouse.mail.infrastructure.adapter.primary.event.NotificationEventPublisher;

public class MailAdapter implements MailServicePort {

    private static final String SUBJECT = "Shipment %s is being returned";

    private static final String BODY = "Your shipment %s could not be delivered and is being returned to you.";

    private final NotificationEventPublisher notificationEventPublisher;

    public MailAdapter(final NotificationEventPublisher notificationEventPublisher) {
        this.notificationEventPublisher = notificationEventPublisher;
    }

    @Override
    public void sendNotification(final DeliverableShipment deliverableShipment) {
        if (!deliverableShipment.hasSenderEmail()) {
            return;
        }
        final Object reference = deliverableShipment.trackingNumber() != null
                ? deliverableShipment.trackingNumber().value()
                : deliverableShipment.shipmentId().getValue();
        notificationEventPublisher.send(NotificationEvent.builder()
                .notification(new NotificationDto(SUBJECT.formatted(reference), BODY.formatted(reference),
                        deliverableShipment.senderEmail()))
                .build());
    }
}
