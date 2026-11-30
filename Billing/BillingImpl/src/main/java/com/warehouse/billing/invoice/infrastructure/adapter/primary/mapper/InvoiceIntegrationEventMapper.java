package com.warehouse.billing.invoice.infrastructure.adapter.primary.mapper;

import com.warehouse.billing.api.event.PaymentExpiredIntegrationEvent;
import com.warehouse.billing.api.event.PaymentRefundedIntegrationEvent;
import com.warehouse.billing.api.event.PriceQuotePaidIntegrationEvent;
import com.warehouse.billing.invoice.application.port.primary.command.CancelInvoiceCommand;
import com.warehouse.billing.invoice.application.port.primary.command.IssueCorrectionCommand;
import com.warehouse.billing.invoice.application.port.primary.command.IssueInvoiceCommand;
import com.warehouse.billing.invoice.application.port.primary.command.MarkInvoicePaidCommand;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCreatedIntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.PaymentStateDto;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;

import java.time.Clock;
import java.util.Optional;

public class InvoiceIntegrationEventMapper {

    private final Clock clock;

    public InvoiceIntegrationEventMapper(final Clock clock) {
        this.clock = clock;
    }

    public Optional<IssueInvoiceCommand> toCommand(final ShipmentCreatedIntegrationEvent event) {
        final ShipmentEventData payload = event.payload();
        if (!PaymentStateDto.UNPAID.equals(payload.paymentState()) || payload.priceQuoteId() == null) {
            return Optional.empty();
        }
        return Optional.of(new IssueInvoiceCommand(payload.priceQuoteId()));
    }

    public Optional<CancelInvoiceCommand> toCommand(final ShipmentCanceledIntegrationEvent event) {
        return Optional.ofNullable(event.payload().priceQuoteId())
                .map(priceQuoteId -> new CancelInvoiceCommand(priceQuoteId, this.clock.instant()));
    }

    public MarkInvoicePaidCommand toCommand(final PriceQuotePaidIntegrationEvent event) {
        return new MarkInvoicePaidCommand(event.payload().priceQuoteId(), event.payload().paymentId(),
                event.payload().paidAt());
    }

    public CancelInvoiceCommand toCommand(final PaymentExpiredIntegrationEvent event) {
        return new CancelInvoiceCommand(event.priceQuoteId(), event.expiredAt());
    }

    public IssueCorrectionCommand toCommand(final PaymentRefundedIntegrationEvent event) {
        return new IssueCorrectionCommand(event.paymentId(), event.refundedAt());
    }
}
