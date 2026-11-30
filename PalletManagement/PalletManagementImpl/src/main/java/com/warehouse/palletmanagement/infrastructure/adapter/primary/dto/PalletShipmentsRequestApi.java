package com.warehouse.palletmanagement.infrastructure.adapter.primary.dto;

import java.util.List;

public record PalletShipmentsRequestApi(List<Long> shipmentIds, List<String> trackingNumbers) {
}
