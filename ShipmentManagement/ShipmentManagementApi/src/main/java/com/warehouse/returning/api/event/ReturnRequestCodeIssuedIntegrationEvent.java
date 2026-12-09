package com.warehouse.returning.api.event;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEventKey;

@IntegrationEventType(value = "return.request.code.issued", version = 1,
        topic = ReturnPackageTopics.RETURN_REQUEST_CODE_ISSUED)
public record ReturnRequestCodeIssuedIntegrationEvent(ShipmentId shipmentId,
                                                      String trackingNumber,
                                                      String code,
                                                      long validMinutes,
                                                      String recipientEmail,
                                                      String recipientFirstName,
                                                      String recipientCountryCode)
        implements IntegrationEvent, IntegrationEventKey {

    @Override
    public String eventKey() {
        return trackingNumber;
    }
}
