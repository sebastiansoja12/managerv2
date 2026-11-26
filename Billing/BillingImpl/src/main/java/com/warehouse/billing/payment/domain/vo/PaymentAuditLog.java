package com.warehouse.billing.payment.domain.vo;

import com.warehouse.billing.payment.domain.enumeration.PaymentAuditLogType;
import com.warehouse.commonassets.helper.FieldDifference;
import com.warehouse.commonassets.identificator.PaymentId;

import java.util.List;
import java.util.Objects;

public record PaymentAuditLog(PaymentId paymentId, PaymentAuditLogType type, List<FieldDifference> changes) {

    public PaymentAuditLog {
        Objects.requireNonNull(paymentId, "Payment ID cannot be null");
        Objects.requireNonNull(type, "Payment audit log type cannot be null");
        changes = List.copyOf(Objects.requireNonNull(changes, "Payment changes cannot be null"));
    }
}
