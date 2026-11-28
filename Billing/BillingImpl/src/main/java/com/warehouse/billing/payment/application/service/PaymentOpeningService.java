package com.warehouse.billing.payment.application.service;

import com.warehouse.billing.payment.application.port.secondary.PaymentDeadlineServicePort;
import com.warehouse.billing.payment.domain.exception.PaymentException;
import com.warehouse.billing.payment.domain.model.Payment;
import com.warehouse.billing.payment.domain.service.PaymentFactory;
import com.warehouse.billing.pricing.application.port.primary.PricingPort;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class PaymentOpeningService {

    private static final Logger log = LoggerFactory.getLogger(PaymentOpeningService.class);

    private final PricingPort pricingPort;

    private final PaymentDeadlineServicePort paymentDeadlineServicePort;

    private final PaymentFactory paymentFactory;

    public PaymentOpeningService(final PricingPort pricingPort,
                                 final PaymentDeadlineServicePort paymentDeadlineServicePort,
                                 final PaymentFactory paymentFactory) {
        this.pricingPort = pricingPort;
        this.paymentDeadlineServicePort = paymentDeadlineServicePort;
        this.paymentFactory = paymentFactory;
    }

    public Optional<Payment> open(final PriceQuoteId priceQuoteId) {
        final Optional<Payment> payment = this.pricingPort.findQuote(priceQuoteId)
                .map(quote -> this.paymentFactory.create(quote.id(), quote.gross(), quote.quotedAt(),
                        this.paymentDeadlineServicePort.paymentDeadline()));
        if (payment.isEmpty()) {
            log.warn("Payment was not opened, price quote {} was not found", priceQuoteId.value());
        }
        return payment;
    }

    public Payment openForCounter(final PriceQuoteId priceQuoteId) {
        return open(priceQuoteId).orElseThrow(() -> new PaymentException(PaymentException.Reason.NOT_FOUND,
                "Price quote was not found"));
    }
}
