package com.warehouse.billing.payment.infrastructure.adapter.primary;

import com.warehouse.billing.api.event.InvoiceIssuedIntegrationEvent;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.billing.payment.domain.exception.PaymentException;
import com.warehouse.billing.payment.infrastructure.adapter.primary.mapper.PaymentIntegrationEventMapper;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PaymentShipmentIntegrationListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentShipmentIntegrationListener.class);

    private final PaymentPort paymentPort;

    private final PaymentIntegrationEventMapper paymentIntegrationEventMapper;

    public PaymentShipmentIntegrationListener(final PaymentPort paymentPort,
                                              final PaymentIntegrationEventMapper paymentIntegrationEventMapper) {
        this.paymentPort = paymentPort;
        this.paymentIntegrationEventMapper = paymentIntegrationEventMapper;
    }

    @IntegrationEventListener(group = "manager-billing-payment")
    public void handle(final InvoiceIssuedIntegrationEvent event) {
        this.paymentIntegrationEventMapper.toCommand(event).ifPresent(this.paymentPort::open);
    }

    @IntegrationEventListener(group = "manager-billing-payment")
    public void handle(final ShipmentCanceledIntegrationEvent event) {
        try {
            this.paymentIntegrationEventMapper.toPriceQuoteId(event).ifPresent(priceQuoteId ->
                    this.paymentPort.handleShipmentCanceled(priceQuoteId, event.previousStatus()));
        } catch (final PaymentException exception) {
            if (PaymentException.Reason.GATEWAY_FAILURE.equals(exception.reason())) {
                throw exception;
            }
            log.warn("Shipment cancellation left the payment unchanged: {}", exception.getMessage());
        }
    }
}
