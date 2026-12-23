package com.warehouse.billing.customer.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;

public record BillingCustomerAccount(UserId userId, TenantId operatorId) {
}
