package com.warehouse.billing.customer.application.port.secondary;

import com.warehouse.billing.customer.domain.vo.BillingCustomerAuditLog;

public interface BillingCustomerAuditLogServicePort {

    void record(final BillingCustomerAuditLog billingCustomerAuditLog);
}
