package com.warehouse.billing.pricing.domain.vo;

import com.warehouse.commonassets.identificator.PriceListId;

import java.time.Instant;

public record PriceListSnapshot(PriceListId priceListId, Instant updatedAt) {
}
