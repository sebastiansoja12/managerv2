package com.warehouse.billing.payment.infrastructure.adapter.primary.mapper;

import com.warehouse.billing.api.event.InvoiceIssuedIntegrationEvent;
import com.warehouse.billing.payment.application.port.primary.command.OpenPaymentCommand;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;

import java.util.Optional;

public class PaymentIntegrationEventMapper {

    private static final String INVOICE_TYPE = "INVOICE";

    public Optional<OpenPaymentCommand> toCommand(final InvoiceIssuedIntegrationEvent event) {
        if (!INVOICE_TYPE.equals(event.type()) || event.priceQuoteId() == null) {
            return Optional.empty();
        }
        return Optional.of(new OpenPaymentCommand(event.priceQuoteId(), true));
    }

    public Optional<PriceQuoteId> toPriceQuoteId(final ShipmentCanceledIntegrationEvent event) {
        return Optional.ofNullable(event.payload().priceQuoteId());
    }
}
