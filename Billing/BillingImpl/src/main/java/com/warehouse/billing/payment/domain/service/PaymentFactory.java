package com.warehouse.billing.payment.domain.service;

import com.warehouse.billing.payment.domain.enumeration.PaymentChannel;
import com.warehouse.billing.payment.domain.enumeration.PaymentMethod;
import com.warehouse.billing.payment.domain.enumeration.PaymentStatus;
import com.warehouse.billing.payment.domain.exception.PaymentException;
import com.warehouse.billing.payment.domain.model.Payment;
import com.warehouse.billing.payment.domain.vo.PaymentActor;
import com.warehouse.commonassets.identificator.InvoiceId;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.model.Money;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

public class PaymentFactory {

    private final Clock clock;

    public PaymentFactory(final Clock clock) {
        this.clock = clock;
    }

    public Payment create(final PriceQuoteId priceQuoteId, final Money amount, final Instant quotedAt,
                          final Duration paymentDeadline) {
        return new Payment(PaymentId.nextId(), priceQuoteId, null, amount, null, null, PaymentStatus.PENDING, null, 0,
                quotedAt.plus(paymentDeadline), this.clock.instant(), null, null, null, null, null, null, null, null,
                null);
    }

    public Payment createManual(final PaymentId paymentId, final InvoiceId invoiceId, final Money amount,
                                final PaymentMethod method, final Instant paidAt, final Instant deadline,
                                final PaymentActor actor, final TaxId buyerTaxId) {
        if (PaymentChannel.ONLINE.equals(method.channel())) {
            throw new PaymentException(PaymentException.Reason.INVALID_REQUEST,
                    "Manual payment accepts only cash, card or bank transfer");
        }
        final Instant now = this.clock.instant();
        return new Payment(paymentId, null, invoiceId, amount, PaymentChannel.MANUAL, method, PaymentStatus.PAID,
                null, 0, deadline == null ? now : deadline, now, paidAt, actor.userId(), actor.departmentId(),
                buyerTaxId, null, null, null, null, null);
    }
}
