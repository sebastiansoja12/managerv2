package com.warehouse.billing.payment.application.port.primary.command;

import com.warehouse.billing.payment.domain.enumeration.PaymentMethod;
import com.warehouse.commonassets.identificator.InvoiceId;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.model.Money;

import java.time.Instant;

public record RecordManualPaymentCommand(PaymentId paymentId,
                                         InvoiceId invoiceId,
                                         Money amount,
                                         PaymentMethod method,
                                         Instant paidAt,
                                         Instant deadline,
                                         TaxId buyerTaxId) {
}
