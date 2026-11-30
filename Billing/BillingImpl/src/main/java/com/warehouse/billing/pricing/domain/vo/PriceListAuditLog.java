package com.warehouse.billing.pricing.domain.vo;

import com.warehouse.billing.pricing.domain.enumeration.PriceListAuditLogType;
import com.warehouse.commonassets.helper.FieldDifference;
import com.warehouse.commonassets.identificator.PriceListId;

import java.util.List;
import java.util.Objects;

public record PriceListAuditLog(PriceListId priceListId, PriceListAuditLogType type, List<FieldDifference> changes) {

    public PriceListAuditLog {
        Objects.requireNonNull(priceListId, "Price list ID cannot be null");
        Objects.requireNonNull(type, "Price list audit log type cannot be null");
        changes = List.copyOf(Objects.requireNonNull(changes, "Price list changes cannot be null"));
    }
}
