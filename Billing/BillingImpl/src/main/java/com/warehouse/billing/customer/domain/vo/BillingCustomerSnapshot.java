package com.warehouse.billing.customer.domain.vo;

import com.warehouse.billing.customer.domain.enumeration.BillingCustomerStatus;
import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.identificator.UserId;

public record BillingCustomerSnapshot(BillingCustomerId billingCustomerId, UserId userId,
                                      BillingCustomerStatus status) {
}
