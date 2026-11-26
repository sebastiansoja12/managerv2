package com.warehouse.billing.invoice.domain.vo;

import com.warehouse.billing.invoice.domain.enumeration.InvoiceAuditLogType;
import com.warehouse.commonassets.helper.FieldDifference;
import com.warehouse.commonassets.identificator.InvoiceId;

import java.util.List;
import java.util.Objects;

public record InvoiceAuditLog(InvoiceId invoiceId, InvoiceAuditLogType type, List<FieldDifference> changes) {

    public InvoiceAuditLog {
        Objects.requireNonNull(invoiceId, "Invoice ID cannot be null");
        Objects.requireNonNull(type, "Invoice audit log type cannot be null");
        changes = List.copyOf(Objects.requireNonNull(changes, "Invoice changes cannot be null"));
    }
}
