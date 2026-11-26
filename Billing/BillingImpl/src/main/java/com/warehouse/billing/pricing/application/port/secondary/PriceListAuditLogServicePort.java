package com.warehouse.billing.pricing.application.port.secondary;

import com.warehouse.billing.pricing.domain.vo.PriceListAuditLog;

public interface PriceListAuditLogServicePort {

    void record(final PriceListAuditLog priceListAuditLog);
}
