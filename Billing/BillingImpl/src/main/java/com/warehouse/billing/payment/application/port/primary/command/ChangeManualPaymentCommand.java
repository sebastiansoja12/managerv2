package com.warehouse.billing.payment.application.port.primary.command;

import com.warehouse.billing.payment.domain.enumeration.PaymentMethod;
import com.warehouse.commonassets.identificator.PaymentId;

import java.time.Instant;

public record ChangeManualPaymentCommand(PaymentId paymentId,
                                         PaymentMethod method,
                                         Instant paidAt) {
}
