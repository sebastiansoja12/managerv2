package com.warehouse.returning.application.listener;

import java.time.Duration;

import org.springframework.stereotype.Component;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.returning.api.event.ClientReturnCreatedIntegrationEvent;
import com.warehouse.returning.api.event.ReturnRequestCodeIssuedIntegrationEvent;
import com.warehouse.returning.domain.event.ClientReturnRegistered;
import com.warehouse.returning.domain.event.ReturnRequestCodeIssued;
import com.warehouse.returning.domain.vo.ReturnRequestCodeState;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

@Component
public class ClientReturnRequestIntegrationEventTranslator {

    @IntegrationEventTranslation
    public ReturnRequestCodeIssuedIntegrationEvent translate(final ReturnRequestCodeIssued event) {
        final ReturnRequestShipment shipment = event.shipment();
        final ReturnRequestCodeState code = event.code();
        return new ReturnRequestCodeIssuedIntegrationEvent(shipment.shipmentId(), shipment.trackingNumber().value(),
                code.value().value(), Duration.between(code.createdAt(), code.expiresAt()).toMinutes(), code.email(),
                shipment.recipientFirstName(), shipment.recipientCountryCode());
    }

    @IntegrationEventTranslation
    public ClientReturnCreatedIntegrationEvent translate(final ClientReturnRegistered event) {
        final ReturnRequestShipment shipment = event.shipment();
        return new ClientReturnCreatedIntegrationEvent(shipment.shipmentId(), shipment.trackingNumber().value(),
                event.returnTrackingNumber().value(), event.returnToken().value(), shipment.recipientEmail(),
                shipment.recipientFirstName(), shipment.recipientCountryCode());
    }
}
