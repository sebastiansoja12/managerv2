package com.warehouse.palletmanagement.infrastructure.adapter.primary.dto;

import java.util.List;

public record PalletUnloadRequestApi(List<Long> missingShipmentIds, List<String> missingTrackingNumbers,
                                     String supplierCode) {
}
