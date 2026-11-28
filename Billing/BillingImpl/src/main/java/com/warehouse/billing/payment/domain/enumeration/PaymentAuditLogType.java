package com.warehouse.billing.payment.domain.enumeration;

public enum PaymentAuditLogType {
    PAID,
    MANUALLY_RECORDED,
    MANUALLY_CHANGED,
    REFUND_REQUESTED,
    REFUNDED,
    REFUND_REJECTED,
    LATE_CHARGE_REFUND_REJECTED
}
