package com.warehouse.billing.payment.application.port.secondary;

import com.warehouse.billing.payment.domain.vo.PaymentAuditLog;

public interface PaymentAuditLogServicePort {

    void record(final PaymentAuditLog paymentAuditLog);
}
