package com.warehouse.billing.customer.domain.vo;

import com.warehouse.billing.customer.domain.enumeration.BillingCustomerAuditLogType;
import com.warehouse.commonassets.helper.FieldDifference;
import com.warehouse.commonassets.identificator.BillingCustomerId;

import java.util.List;
import java.util.Objects;

public record BillingCustomerAuditLog(BillingCustomerId billingCustomerId, BillingCustomerAuditLogType type, List<FieldDifference> changes) {

    public BillingCustomerAuditLog {
        Objects.requireNonNull(billingCustomerId, "Business customer ID cannot be null");
        Objects.requireNonNull(type, "Business customer audit log type cannot be null");
        changes = List.copyOf(Objects.requireNonNull(changes, "Business customer changes cannot be null"));
    }
}
