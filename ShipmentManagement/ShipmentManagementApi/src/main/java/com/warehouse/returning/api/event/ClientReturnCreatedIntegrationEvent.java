package com.warehouse.returning.api.event;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

@IntegrationEventType(value = "return.client.created", version = 1, topic = ReturnPackageTopics.CLIENT_RETURN_CREATED)
public record ClientReturnCreatedIntegrationEvent(ShipmentId shipmentId,
                                                  String trackingNumber,
                                                  String returnTrackingNumber,
                                                  String returnToken,
                                                  String recipientEmail,
                                                  String recipientFirstName,
                                                  String recipientCountryCode)
        implements IntegrationEvent, IntegrationEventKey {

    @Override
    public String eventKey() {
        return trackingNumber;
    }
}
