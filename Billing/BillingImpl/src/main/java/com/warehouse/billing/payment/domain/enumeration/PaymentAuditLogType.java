package com.warehouse.billing.payment.domain.enumeration;

public enum PaymentAuditLogType {
    PAID,
    REFUND_REQUESTED,
    REFUNDED,
    REFUND_REJECTED,
    LATE_CHARGE_REFUND_REJECTED
}
