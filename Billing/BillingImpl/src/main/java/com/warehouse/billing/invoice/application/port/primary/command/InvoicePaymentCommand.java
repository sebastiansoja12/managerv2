package com.warehouse.billing.invoice.application.port.primary.command;

import com.warehouse.billing.payment.domain.enumeration.PaymentMethod;
import com.warehouse.commonassets.identificator.InvoiceId;

import java.time.Instant;

public record InvoicePaymentCommand(InvoiceId invoiceId,
                                    PaymentMethod method,
                                    Instant paidAt) {
}
