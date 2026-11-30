package com.warehouse.billing.invoice.application.port.secondary;

import com.warehouse.billing.invoice.domain.vo.InvoiceAuditLog;

public interface InvoiceAuditLogServicePort {

    void record(final InvoiceAuditLog invoiceAuditLog);
}
